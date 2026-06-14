package com.example.bam.accesscontrol.dto;

public record AccessCheckResponse(boolean granted, String reason, Long userId) {
}
