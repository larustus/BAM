package com.example.bam.usermanager.repository;

import com.example.bam.usermanager.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmployeeNumber(String employeeNumber);
}
