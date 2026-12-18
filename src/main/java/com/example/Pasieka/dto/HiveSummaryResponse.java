package com.example.Pasieka.dto;
import java.time.OffsetDateTime;

public record HiveSummaryResponse(
        int hiveId,
        String beeRace,
        Double tempC,
        Double humidityPct,
        String statusOverall,
        String audioConclusion,
        OffsetDateTime lastUpdate
) {}