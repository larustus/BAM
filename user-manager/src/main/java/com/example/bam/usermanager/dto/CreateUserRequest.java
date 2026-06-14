package com.example.bam.usermanager.dto;

public record CreateUserRequest(
        String firstName,
        String lastName,
        String email,
        String employeeNumber,
        String role
) {
}
