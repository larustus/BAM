package com.example.bam.accesscontrol.dto;

public record AccessCheckRequest(
        String badgeNumber,
        Long buildingId,
        Long locationId,
        Long turnstileId
) {
}
