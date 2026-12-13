package com.example.Pasieka.dto;

public record HiveDashboardResponse(
        int hiveId,
        String beeRace,
        String season,
        MicroclimateReadingDto microclimate,
        AudioAnalysisDto acoustics
) {}