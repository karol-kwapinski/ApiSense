package com.example.Pasieka.dto;
import com.example.Pasieka.model.AudioAnalysis;
import com.example.Pasieka.model.SensorMeasurement;

public record HiveDashboardResponse(
        int hiveId,
        String beeRace,
        String season,
        SensorMeasurement microclimate,
        AudioAnalysis acoustics
) {}
