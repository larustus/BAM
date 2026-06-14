package com.example.bam.usermanager.repository;

import com.example.bam.usermanager.entity.Badge;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BadgeRepository extends JpaRepository<Badge, Long> {

    Optional<Badge> findByBadgeNumber(String badgeNumber);
}
