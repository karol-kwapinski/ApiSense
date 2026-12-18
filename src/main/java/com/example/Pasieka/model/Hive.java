package com.example.Pasieka.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "hives")
@Getter @Setter @NoArgsConstructor
public class Hive {

    @Id
    @Column(name = "device_id")
    private Long deviceId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "device_id")
    private Device device;

    @Column(name = "hive_number", nullable = false, unique = true)
    private Integer hiveNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "race_id")
    private BeeRace race;

    @Column(name = "notes", length = 500)
    private String notes;
}