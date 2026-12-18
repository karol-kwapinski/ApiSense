package com.example.Pasieka.dto;
import java.time.OffsetDateTime;

public record DeviceEventRequest(
        String mode,
        Integer deviceId,
        OffsetDateTime timestamp,
        String type,
        String description
) {}