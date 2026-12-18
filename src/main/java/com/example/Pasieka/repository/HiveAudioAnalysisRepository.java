package com.example.Pasieka.repository;
import com.example.Pasieka.model.HiveAudioAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface HiveAudioAnalysisRepository extends JpaRepository<HiveAudioAnalysis, Long> {
    Optional<HiveAudioAnalysis> findFirstByDeviceIdOrderByRecordedAtDesc(Long deviceId);
}