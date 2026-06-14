package com.example.bam.accesscontrol.repository;

import com.example.bam.accesscontrol.entity.AccessAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessAttemptRepository extends JpaRepository<AccessAttempt, Long> {
}
