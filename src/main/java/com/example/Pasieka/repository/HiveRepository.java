package com.example.Pasieka.repository;
import com.example.Pasieka.model.Hive;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface HiveRepository extends JpaRepository<Hive, Long> {
    Optional<Hive> findByHiveNumber(Integer hiveNumber);
    List<Hive> findAllByOrderByHiveNumberAsc();
}