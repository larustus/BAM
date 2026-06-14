package com.example.bam.buildingmanager.repository;

import com.example.bam.buildingmanager.entity.Turnstile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TurnstileRepository extends JpaRepository<Turnstile, Long> {
}
