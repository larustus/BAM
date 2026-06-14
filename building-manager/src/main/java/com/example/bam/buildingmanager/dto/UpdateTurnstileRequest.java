package com.example.bam.buildingmanager.dto;

public record UpdateTurnstileRequest(Long locationId, String name, Boolean active) {
}
