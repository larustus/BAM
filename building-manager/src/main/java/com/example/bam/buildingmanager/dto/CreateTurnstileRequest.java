package com.example.bam.buildingmanager.dto;

public record CreateTurnstileRequest(Long locationId, String name, Boolean active) {
}
