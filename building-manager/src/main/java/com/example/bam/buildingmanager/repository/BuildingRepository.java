package com.example.bam.buildingmanager.repository;

import com.example.bam.buildingmanager.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BuildingRepository extends JpaRepository<Building, Long> {
}
