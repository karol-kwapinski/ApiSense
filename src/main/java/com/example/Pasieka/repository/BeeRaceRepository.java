package com.example.Pasieka.repository;
import com.example.Pasieka.model.BeeRace;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BeeRaceRepository extends JpaRepository<BeeRace, Long> {
    Optional<BeeRace> findByName(String name);
}