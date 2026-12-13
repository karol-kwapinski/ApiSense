package com.example.Pasieka.dto;

import java.time.LocalDateTime;

public record HiveSummaryResponse(
        int hiveId,
        String beeRace,
        Double tempC,
        Double humidityPct,
        String statusOverall,
        String audioConclusion,
        LocalDateTime lastUpdate
) {}
