package com.example.Pasieka.dto;
import java.time.OffsetDateTime;

public record AlertDto(
        Long id,
        String deviceCode,
        String source,
        String severity,
        String code,
        String message,
        OffsetDateTime triggeredAt,
        OffsetDateTime acknowledgedAt
) {}