package com.example.bam.accesscontrol.dto;

import java.time.LocalDate;

public record CreatePermissionRequest(
        Long userId,
        Long buildingId,
        Long locationId,
        LocalDate validFrom,
        LocalDate validTo,
        Boolean active
) {
}
