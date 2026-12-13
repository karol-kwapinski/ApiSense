package com.example.Pasieka.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "alerts")
@Getter @Setter @NoArgsConstructor
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "source", nullable = false, length = 20)
    private String source; // MICROCLIMATE | AUDIO | OUTDOOR

    @Column(name = "severity", nullable = false, length = 20)
    private String severity; // WARN | CRITICAL

    @Column(name = "code", nullable = false, length = 100)
    private String code;

    @Column(name = "message", nullable = false, length = 500)
    private String message;

    @Column(name = "triggered_at", nullable = false)
    private OffsetDateTime triggeredAt = OffsetDateTime.now(ZoneOffset.UTC);

    @Column(name = "acknowledged_at")
    private OffsetDateTime acknowledgedAt;
}