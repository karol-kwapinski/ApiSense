package com.example.Pasieka.repository;
import com.example.Pasieka.model.HiveMicroclimateReading;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface HiveMicroclimateReadingRepository extends JpaRepository<HiveMicroclimateReading, Long> {
    Optional<HiveMicroclimateReading> findFirstByDeviceIdOrderByRecordedAtDesc(Long deviceId);
    List<HiveMicroclimateReading> findTop60ByDeviceIdOrderByRecordedAtDesc(Long deviceId);
}