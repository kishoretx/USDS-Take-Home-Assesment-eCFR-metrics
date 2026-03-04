// src/test/java/gov/usds/ecfrmetrics/controller/AgencyControllerTests.java
package gov.usds.ecfrmetrics;

import gov.usds.ecfrmetrics.controller.AgencyController;
import gov.usds.ecfrmetrics.dto.AgencySummaryDto;
import gov.usds.ecfrmetrics.service.AgencyService;
import gov.usds.ecfrmetrics.service.EcfrIngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AgencyController.class)
class AgencyControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AgencyService agencyService;

    @MockBean
    private EcfrIngestionService ecfrIngestionService;

    @Test
    void listAgencies_returnsJsonArray() throws Exception {
        AgencySummaryDto dto = new AgencySummaryDto(
                1L,
                "Department of Commerce",
                10_000L,
                100L,
                100.0,
                "abc123"
        );

        when(agencyService.getAgencySummaries())
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/agencies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Department of Commerce")))
                .andExpect(jsonPath("$[0].wordCount", is(10_000)))
                .andExpect(jsonPath("$[0].sectionCount", is(100)));
    }

    @Test
    void ingestSnapshot_returns202Accepted() throws Exception {
        doNothing().when(ecfrIngestionService)
                .ingestSnapshot(org.mockito.Mockito.any());

        mockMvc.perform(post("/api/admin/ingest")
                        .param("snapshotDate", "2025-12-31"))
                .andExpect(status().isAccepted());
    }
}
