// src/main/java/gov/usds/ecfrmetrics/service/EcfrIngestionService.java
package gov.usds.ecfrmetrics.service;

import gov.usds.ecfrmetrics.model.Agency;
import gov.usds.ecfrmetrics.model.AgencySnapshot;
import gov.usds.ecfrmetrics.repository.AgencyHistoryPointRepository;
import gov.usds.ecfrmetrics.repository.AgencyRepository;
import gov.usds.ecfrmetrics.repository.AgencySnapshotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.*;

@Service
public class EcfrIngestionService {

    private static final String ECFR_BASE = "https://www.ecfr.gov/api/";
    private static final String AGENCIES_ENDPOINT = ECFR_BASE + "admin/v1/agencies.json";
    private static final String SEARCH_ENDPOINT = ECFR_BASE + "search/v1/results?query={query}";

    private final RestTemplate restTemplate;
    private final AgencyRepository agencyRepository;
    private final AgencySnapshotRepository snapshotRepository;
    private final AgencyHistoryPointRepository historyRepository;

    public EcfrIngestionService(RestTemplate restTemplate,
                                AgencyRepository agencyRepository,
                                AgencySnapshotRepository snapshotRepository,
                                AgencyHistoryPointRepository historyRepository) {
        this.restTemplate = restTemplate;
        this.agencyRepository = agencyRepository;
        this.snapshotRepository = snapshotRepository;
        this.historyRepository = historyRepository;
    }

    /**
     * Main entry point called by /api/admin/ingest.
     * For the given snapshotDate, fetch text grouped by agency and compute metrics.
     */
    @Transactional
    public void ingestSnapshot(LocalDate snapshotDate) {
        // Ensure agencies are imported from eCFR metadata
        importAgenciesIfEmpty();

        Map<String, String> agencyTextByCode = fetchAndGroupTextByAgency(snapshotDate);

        for (Map.Entry<String, String> entry : agencyTextByCode.entrySet()) {
            String agencyCode = entry.getKey();
            String fullText = entry.getValue();

            Agency agency = agencyRepository
                    .findByEcfrAgencyCode(agencyCode)
                    .orElse(null);

            if (agency == null) {
                // If we haven't imported this agency (unlikely), skip
                continue;
            }

            long wordCount = computeWordCount(fullText);
            long sectionCount = estimateSectionCount(fullText);
            String checksum = computeChecksum(fullText);
            double density = computeRegulatoryDensity(wordCount, sectionCount);

            AgencySnapshot snapshot = new AgencySnapshot();
            snapshot.setAgency(agency);
            snapshot.setSnapshotDate(snapshotDate);
            snapshot.setWordCount(wordCount);
            snapshot.setSectionCount(sectionCount);
            snapshot.setChecksum(checksum);
            snapshot.setRegulatoryDensity(density);

            snapshotRepository.save(snapshot);

            // TODO: if you want wordsAdded/wordsRemoved, compare with previous snapshot
            // and save AgencyHistoryPoint via historyRepository
        }
    }

    /**
     * Import agencies from /admin/v1/agencies.json if the table is empty.
     */
    @Transactional
    public void importAgenciesIfEmpty() {
        if (agencyRepository.count() > 0) {
            return;
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> root =
                restTemplate.getForObject(AGENCIES_ENDPOINT, Map.class);

        if (root == null) {
            return;
        }

        Object items = root.get("agencies");
        if (!(items instanceof List)) {
            return;
        }

        @SuppressWarnings("unchecked")
        List<Object> rawList = (List<Object>) items;

        for (Object obj : rawList) {
            if (!(obj instanceof Map)) {
                continue;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> raw = (Map<String, Object>) obj;

            // from your JSON: "short_name" and "name"
            String code = objectsToString(raw.get("short_name"));
            String name = objectsToString(raw.get("name"));

            if (code == null || code.isBlank()) {
                continue;
            }

            Agency agency = agencyRepository.findByEcfrAgencyCode(code)
                    .orElseGet(Agency::new);

            agency.setEcfrAgencyCode(code);             // e.g. "ACUS"
            agency.setName(name != null ? name : code); // full name

            agencyRepository.save(agency);
        }
    }


    /**
     * Fetch regulation text and group by agency code.
     *
     * This uses a very simple strategy:
     *  - For each known agency, run a search query using the agency name.
     *  - Concatenate the "text" field from each result into a single string per agency.
     *
     * You can refine this with better filters once you inspect the real search API payload.
     */
    /*
    private Map<String, String> fetchAndGroupTextByAgency(LocalDate snapshotDate) {
        Map<String, StringBuilder> builders = new HashMap<>();

        List<Agency> agencies = agencyRepository.findAll();
        for (Agency agency : agencies) {
            String query = agency.getName(); // basic search by agency name

            @SuppressWarnings("unchecked")
            Map<String, Object> response =
                    restTemplate.getForObject(SEARCH_ENDPOINT, Map.class, query);

            if (response == null) {
                continue;
            }

            // Adjust "results" / "data" and "text" / "snippet" keys to match actual JSON
            Object resultsObj = response.get("results");
            if (resultsObj == null) {
                resultsObj = response.get("data");
            }

            if (!(resultsObj instanceof List)) {
                continue;
            }

            @SuppressWarnings("unchecked")
            List<Object> resultsList = (List<Object>) resultsObj;

            StringBuilder sb = new StringBuilder();
            for (Object item : resultsList) {
                if (!(item instanceof Map)) {
                    continue;
                }

                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) item;

                Object textObj = map.get("text");
                if (textObj == null) {
                    textObj = map.get("snippet");
                }

                String text = objectsToString(textObj);
                if (text != null && !text.isBlank()) {
                    sb.append(text).append("\n");
                }
            }

            if (sb.length() > 0) {
                builders
                        .computeIfAbsent(agency.getEcfrAgencyCode(), k -> new StringBuilder())
                        .append(sb);
            }
        }

        Map<String, String> result = new HashMap<>();
        builders.forEach((code, sb) -> result.put(code, sb.toString()));
        return result;
    }
*/
    private Map<String, String> fetchAndGroupTextByAgency(LocalDate snapshotDate) {
        Map<String, StringBuilder> builders = new HashMap<>();

        List<Agency> agencies = agencyRepository.findAll();
        for (Agency agency : agencies) {
            String query = agency.getName(); // search by full agency name

            @SuppressWarnings("unchecked")
            Map<String, Object> response =
                    restTemplate.getForObject(SEARCH_ENDPOINT, Map.class, query);

            if (response == null) {
                continue;
            }

            // From your JSON: results[]
            Object resultsObj = response.get("results");
            if (!(resultsObj instanceof List)) {
                continue;
            }

            @SuppressWarnings("unchecked")
            List<Object> resultsList = (List<Object>) resultsObj;

            StringBuilder sb = new StringBuilder();
            for (Object item : resultsList) {
                if (!(item instanceof Map)) {
                    continue;
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) item;

                // From your JSON: full_text_excerpt
                String excerpt = objectsToString(map.get("full_text_excerpt"));
                if (excerpt != null && !excerpt.isBlank()) {
                    sb.append(excerpt).append("\n");
                }
            }

            if (sb.length() > 0) {
                builders
                        .computeIfAbsent(agency.getEcfrAgencyCode(), k -> new StringBuilder())
                        .append(sb);
            }
        }

        Map<String, String> result = new HashMap<>();
        builders.forEach((code, sb) -> result.put(code, sb.toString()));
        return result;
    }

    private long computeWordCount(String text) {
        if (text == null || text.isBlank()) {
            return 0L;
        }
        return Arrays.stream(text.split("\\s+"))
                .filter(s -> !s.isBlank())
                .count();
    }

    private long estimateSectionCount(String text) {
        if (text == null || text.isBlank()) {
            return 0L;
        }
        // Simple heuristic: count "§" as section markers
        return Math.max(1L, text.split("§").length - 1L);
    }

    private String computeChecksum(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    text == null ? new byte[0] : text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private double computeRegulatoryDensity(long words, long sections) {
        if (sections <= 0) {
            return 0.0;
        }
        return (double) words / sections;
    }

    private String objectsToString(Object value) {
        return value != null ? String.valueOf(value) : null;
    }
}
