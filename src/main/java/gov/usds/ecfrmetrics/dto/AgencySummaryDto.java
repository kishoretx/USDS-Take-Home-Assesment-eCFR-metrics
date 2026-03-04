package gov.usds.ecfrmetrics.dto;

public record AgencySummaryDto(
        Long id,
        String name,
        long wordCount,
        long sectionCount,
        double regulatoryDensity,
        String checksum
) {}
