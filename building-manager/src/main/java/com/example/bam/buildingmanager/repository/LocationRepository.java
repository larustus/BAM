package com.example.bam.buildingmanager.repository;

import com.example.bam.buildingmanager.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationRepository extends JpaRepository<Location, Long> {
}
