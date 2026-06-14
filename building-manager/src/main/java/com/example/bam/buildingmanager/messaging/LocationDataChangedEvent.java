package com.example.bam.buildingmanager.messaging;

import java.time.Instant;

public record LocationDataChangedEvent(
        String eventType,
        String entityType,
        Long entityId,
        Long buildingId,
        Long locationId,
        Instant occurredAt
) {
}
