package com.example.bam.accesscontrol.dto;

public record BadgeResponse(Long id, String badgeNumber, Long userId, boolean active) {
}
