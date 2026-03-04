// src/main/java/gov/usds/ecfrmetrics/controller/AgencyController.java
package gov.usds.ecfrmetrics.controller;

import gov.usds.ecfrmetrics.dto.AgencyDetailViewDto;
import gov.usds.ecfrmetrics.dto.AgencyHistoryPointDto;
import gov.usds.ecfrmetrics.dto.AgencySummaryDto;
import gov.usds.ecfrmetrics.service.AgencyService;
import gov.usds.ecfrmetrics.service.EcfrIngestionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AgencyController {

    private final AgencyService agencyService;
    private final EcfrIngestionService ecfrIngestionService;

    public AgencyController(AgencyService agencyService,
                            EcfrIngestionService ecfrIngestionService) {
        this.agencyService = agencyService;
        this.ecfrIngestionService = ecfrIngestionService;
    }

    /**
     * Trigger ingestion of a snapshot for the given date.
     *
     * Example:
     * POST /api/admin/ingest?snapshotDate=2025-12-31
     */
    @PostMapping("/admin/ingest")
    public ResponseEntity<Void> ingestSnapshot(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate snapshotDate) {

        ecfrIngestionService.ingestSnapshot(snapshotDate);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    /**
     * List all agencies with their latest metrics.
     *
     * GET /api/agencies
     */
    @GetMapping("/agencies")
    public List<AgencySummaryDto> listAgencies() {
        return agencyService.getAgencySummaries();
    }

    /**
     * Get detailed view for a single agency including history.
     *
     * GET /api/agencies/{id}
     */
    @GetMapping("/agencies/{id}")
    public AgencyDetailViewDto getAgency(@PathVariable Long id) {
        return agencyService.getAgencyDetail(id);
    }

    /**
     * Get historical metrics for an agency within a date range.
     *
     * GET /api/agencies/{id}/metrics?from=YYYY-MM-DD&to=YYYY-MM-DD
     */
    @GetMapping("/agencies/{id}/metrics")
    public List<AgencyHistoryPointDto> getMetrics(
            @PathVariable Long id,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to) {

        return agencyService.getMetrics(id, from, to);
    }

    /**
     * Convenience endpoint: latest snapshot metrics for an agency
     * (similar data to what is in AgencySummaryDto).
     *
     * GET /api/agencies/{id}/snapshot/latest
     */
    @GetMapping("/agencies/{id}/snapshot/latest")
    public AgencySummaryDto getLatestSnapshot(@PathVariable Long id) {
        // reuse the summary logic and just return that DTO
        return agencyService.getAgencySummaries().stream()
                .filter(a -> a.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Agency not found: " + id));
    }
}
