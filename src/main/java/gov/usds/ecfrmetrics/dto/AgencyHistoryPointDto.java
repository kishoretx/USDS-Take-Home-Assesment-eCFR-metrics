package gov.usds.ecfrmetrics.dto;

import java.time.LocalDate;

public record AgencyHistoryPointDto(
        LocalDate date,
        long wordCount,
        long wordsAdded,
        long wordsRemoved
) {}
