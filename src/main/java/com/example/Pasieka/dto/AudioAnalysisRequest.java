package com.example.Pasieka.dto;
import java.time.OffsetDateTime;

public record AudioAnalysisRequest(
        Integer hiveId,
        OffsetDateTime timestamp,
        String fileName,
        String beeRace,
        String season,
        Double energyVentilation,
        Double energyDrone,
        Double energyQueen,
        Double energyHiss,
        Double peakFreq,
        String conclusion,
        String alertCode
) {}