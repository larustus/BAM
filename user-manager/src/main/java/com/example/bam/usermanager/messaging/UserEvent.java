package com.example.bam.usermanager.messaging;

import java.time.Instant;

public record UserEvent(
        String eventType,
        Long userId,
        String email,
        String employeeNumber,
        Instant occurredAt
) {
}
