package com.example.Pasieka.repository;
import com.example.Pasieka.model.DeviceCommand;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeviceCommandRepository extends JpaRepository<DeviceCommand, Long> {
    List<DeviceCommand> findByDeviceIdAndExecutedFalseOrderByCreatedAtAsc(Long deviceId);
}