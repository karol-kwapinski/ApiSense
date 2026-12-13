package com.example.Pasieka.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bee_races")
@Getter @Setter @NoArgsConstructor
public class BeeRace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "t01_crit_heat", nullable = false) private Double t01CritHeat;
    @Column(name = "t02_warn_stress_heat", nullable = false) private Double t02WarnStressHeat;
    @Column(name = "t03_adult_norm_max", nullable = false) private Double t03AdultNormMax;
    @Column(name = "t04_brood_warn_max", nullable = false) private Double t04BroodWarnMax;
    @Column(name = "t05_brood_ideal_max", nullable = false) private Double t05BroodIdealMax;
    @Column(name = "t06_brood_ideal_min", nullable = false) private Double t06BroodIdealMin;
    @Column(name = "t07_brood_warn_min", nullable = false) private Double t07BroodWarnMin;
    @Column(name = "t08_adult_norm_min", nullable = false) private Double t08AdultNormMin;
    @Column(name = "t09_warn_stress_cold", nullable = false) private Double t09WarnStressCold;
    @Column(name = "t10_crit_cold", nullable = false) private Double t10CritCold;

    @Column(name = "h01_crit_winter", nullable = false) private Double h01CritWinter;
    @Column(name = "h02_warn_winter", nullable = false) private Double h02WarnWinter;
    @Column(name = "h03_crit_egg_dry", nullable = false) private Double h03CritEggDry;
    @Column(name = "h04_warn_egg_max", nullable = false) private Double h04WarnEggMax;
    @Column(name = "h05_adult_norm_min", nullable = false) private Double h05AdultNormMin;
    @Column(name = "h06_adult_norm_max", nullable = false) private Double h06AdultNormMax;
    @Column(name = "h07_hatch_ideal_min", nullable = false) private Double h07HatchIdealMin;
    @Column(name = "h08_hatch_ideal_max", nullable = false) private Double h08HatchIdealMax;
    @Column(name = "h09_adult_ideal_min", nullable = false) private Double h09AdultIdealMin;
    @Column(name = "h10_adult_ideal_max", nullable = false) private Double h10AdultIdealMax;
    @Column(name = "h11_warn_fungus", nullable = false) private Double h11WarnFungus;
    @Column(name = "h12_crit_fungus", nullable = false) private Double h12CritFungus;
}