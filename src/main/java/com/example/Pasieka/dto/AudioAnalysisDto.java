package com.example.Pasieka.dto;
import java.time.OffsetDateTime;

public record AudioAnalysisDto(
        Long id,
        OffsetDateTime timestamp,
        Integer hiveId,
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