package com.example.bam.accesscontrol.dto;

public record TurnstileResponse(Long id, Long buildingId, Long locationId, String name, boolean active) {
}
