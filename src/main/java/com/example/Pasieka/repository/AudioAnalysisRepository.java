package com.example.Pasieka.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Pasieka.model.AudioAnalysis;

import java.util.Optional;

public interface AudioAnalysisRepository extends JpaRepository<AudioAnalysis, Long> {
    Optional<AudioAnalysis> findFirstByHiveIdOrderByTimestampDesc(Integer hiveId);
}