package gov.usds.ecfrmetrics;

import gov.usds.ecfrmetrics.dto.AgencySummaryDto;
import gov.usds.ecfrmetrics.model.Agency;
import gov.usds.ecfrmetrics.model.AgencySnapshot;
import gov.usds.ecfrmetrics.repository.AgencyRepository;
import gov.usds.ecfrmetrics.repository.AgencySnapshotRepository;
import gov.usds.ecfrmetrics.service.AgencyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AgencyServiceTests {

    private AgencyRepository agencyRepository;
    private AgencySnapshotRepository snapshotRepository;
    private AgencyService agencyService;

    @BeforeEach
    void setUp() {
        agencyRepository = mock(AgencyRepository.class);
        snapshotRepository = mock(AgencySnapshotRepository.class);
        agencyService = new AgencyService(agencyRepository, snapshotRepository);
    }

    @Test
    void getAgencySummaries_returnsLatestMetrics() {
        Agency agency = new Agency();
        agency.setEcfrAgencyCode("DOC");
        agency.setName("Department of Commerce");

        AgencySnapshot snapshot = new AgencySnapshot();
        snapshot.setAgency(agency);
        snapshot.setSnapshotDate(LocalDate.of(2025, 12, 31));
        snapshot.setWordCount(10_000L);
        snapshot.setSectionCount(100L);
        snapshot.setChecksum("abc123");
        snapshot.setRegulatoryDensity(100.0);

        when(agencyRepository.findAll()).thenReturn(List.of(agency));
        when(snapshotRepository.findTopByAgencyOrderBySnapshotDateDesc(agency))
                .thenReturn(Optional.of(snapshot));

        List<AgencySummaryDto> result = agencyService.getAgencySummaries();

        assertThat(result).hasSize(1);
        AgencySummaryDto dto = result.get(0);
        assertThat(dto.name()).isEqualTo("Department of Commerce");
        assertThat(dto.wordCount()).isEqualTo(10_000L);
        assertThat(dto.sectionCount()).isEqualTo(100L);
        assertThat(dto.regulatoryDensity()).isEqualTo(100.0);
        assertThat(dto.checksum()).isEqualTo("abc123");

        verify(agencyRepository, times(1)).findAll();
        verify(snapshotRepository, times(1))
                .findTopByAgencyOrderBySnapshotDateDesc(ArgumentMatchers.eq(agency));
    }
}
