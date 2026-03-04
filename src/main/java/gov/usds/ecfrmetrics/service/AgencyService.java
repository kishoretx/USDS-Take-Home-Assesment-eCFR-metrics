// src/main/java/gov/usds/ecfrmetrics/service/AgencyService.java
package gov.usds.ecfrmetrics.service;

import gov.usds.ecfrmetrics.dto.AgencyDetailViewDto;
import gov.usds.ecfrmetrics.dto.AgencyHistoryPointDto;
import gov.usds.ecfrmetrics.dto.AgencySummaryDto;
import gov.usds.ecfrmetrics.model.Agency;
import gov.usds.ecfrmetrics.model.AgencySnapshot;
import gov.usds.ecfrmetrics.repository.AgencyRepository;
import gov.usds.ecfrmetrics.repository.AgencySnapshotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AgencyService {

    private final AgencyRepository agencyRepository;
    private final AgencySnapshotRepository snapshotRepository;

    public AgencyService(AgencyRepository agencyRepository,
                         AgencySnapshotRepository snapshotRepository) {
        this.agencyRepository = agencyRepository;
        this.snapshotRepository = snapshotRepository;
    }

    public List<AgencySummaryDto> getAgencySummaries() {
        return agencyRepository.findAll().stream()
                .map(this::toSummary)
                .sorted(Comparator.comparing(AgencySummaryDto::name))
                .toList();
    }

    public AgencyDetailViewDto getAgencyDetail(Long id) {
        Agency agency = agencyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Agency not found: " + id));

        AgencySummaryDto summary = toSummary(agency);

        List<AgencySnapshot> snapshots =
                snapshotRepository.findByAgencyOrderBySnapshotDateAsc(agency);

        List<AgencyHistoryPointDto> history = snapshots.stream()
                .map(s -> new AgencyHistoryPointDto(
                        s.getSnapshotDate(),
                        s.getWordCount(),
                        0L,      // fill with actual wordsAdded if you compute it
                        0L       // fill with actual wordsRemoved if you compute it
                ))
                .toList();

        return new AgencyDetailViewDto(summary, history);
    }

    public List<AgencyHistoryPointDto> getMetrics(Long agencyId,
                                                  LocalDate from,
                                                  LocalDate to) {
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new IllegalArgumentException("Agency not found: " + agencyId));

        List<AgencySnapshot> snapshots =
                snapshotRepository.findByAgencyAndSnapshotDateBetweenOrderBySnapshotDateAsc(
                        agency, from, to);

        return snapshots.stream()
                .map(s -> new AgencyHistoryPointDto(
                        s.getSnapshotDate(),
                        s.getWordCount(),
                        0L,
                        0L
                ))
                .toList();
    }

    private AgencySummaryDto toSummary(Agency agency) {
        return snapshotRepository.findTopByAgencyOrderBySnapshotDateDesc(agency)
                .map(s -> new AgencySummaryDto(
                        agency.getId(),
                        agency.getName(),
                        s.getWordCount(),
                        s.getSectionCount(),
                        s.getRegulatoryDensity(),
                        s.getChecksum()
                ))
                .orElseGet(() -> new AgencySummaryDto(
                        agency.getId(),
                        agency.getName(),
                        0L,
                        0L,
                        0.0,
                        ""
                ));
    }
}
