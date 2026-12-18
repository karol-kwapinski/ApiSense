package com.example.Pasieka.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "devices")
@Getter @Setter @NoArgsConstructor
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_code", nullable = false, unique = true, length = 50)
    private String externalCode;

    @Column(name = "device_type", nullable = false, length = 20)
    private String deviceType; // HIVE | OUTDOOR

    @Column(name = "device_number", nullable = false)
    private Integer deviceNumber;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "location_desc", length = 255)
    private String locationDesc;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now(ZoneOffset.UTC);
}