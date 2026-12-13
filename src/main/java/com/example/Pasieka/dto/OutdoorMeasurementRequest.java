package com.example.Pasieka.dto;
import java.time.OffsetDateTime;

public record OutdoorMeasurementRequest(
        Integer deviceId,
        OffsetDateTime timestamp,
        Long uptimeS,
        Double tempC,
        Double humidityPct,
        Double pressureHpa,
        Double pm25,
        Double pm10,
        String statusWeather,
        String statusAir,
        String season
) {}