package gov.usds.ecfrmetrics.dto;

import java.util.List;

public record AgencyDetailViewDto(
        AgencySummaryDto summary,
        List<AgencyHistoryPointDto> history
) {}
