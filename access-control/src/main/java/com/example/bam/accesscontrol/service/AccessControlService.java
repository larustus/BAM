package com.example.bam.accesscontrol.service;

import com.example.bam.accesscontrol.client.BuildingManagerClient;
import com.example.bam.accesscontrol.client.UserManagerClient;
import com.example.bam.accesscontrol.dto.AccessCheckRequest;
import com.example.bam.accesscontrol.dto.AccessCheckResponse;
import com.example.bam.accesscontrol.dto.BadgeResponse;
import com.example.bam.accesscontrol.dto.CreatePermissionRequest;
import com.example.bam.accesscontrol.dto.TurnstileResponse;
import com.example.bam.accesscontrol.entity.AccessAttempt;
import com.example.bam.accesscontrol.entity.AccessPermission;
import com.example.bam.accesscontrol.repository.AccessAttemptRepository;
import com.example.bam.accesscontrol.repository.AccessPermissionRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AccessControlService {

    private final AccessPermissionRepository permissionRepository;
    private final AccessAttemptRepository attemptRepository;
    private final UserManagerClient userManagerClient;
    private final BuildingManagerClient buildingManagerClient;

    public AccessControlService(
            AccessPermissionRepository permissionRepository,
            AccessAttemptRepository attemptRepository,
            UserManagerClient userManagerClient,
            BuildingManagerClient buildingManagerClient
    ) {
        this.permissionRepository = permissionRepository;
        this.attemptRepository = attemptRepository;
        this.userManagerClient = userManagerClient;
        this.buildingManagerClient = buildingManagerClient;
    }

    public AccessPermission createPermission(CreatePermissionRequest request) {
        AccessPermission permission = new AccessPermission();
        permission.setUserId(request.userId());
        permission.setBuildingId(request.buildingId());
        permission.setLocationId(request.locationId());
        permission.setValidFrom(request.validFrom());
        permission.setValidTo(request.validTo());
        permission.setActive(request.active() == null || request.active());
        return permissionRepository.save(permission);
    }

    public List<AccessPermission> findPermissionsForUser(Long userId) {
        return permissionRepository.findByUserId(userId);
    }

    public List<AccessAttempt> findAllAttempts() {
        return attemptRepository.findAll();
    }

    public AccessCheckResponse checkAccess(AccessCheckRequest request) {
        BadgeResponse badge = userManagerClient.findBadge(request.badgeNumber()).orElse(null);
        if (badge == null) {
            return saveAttemptAndRespond(request, null, false, "Badge not found");
        }
        if (!badge.active()) {
            return saveAttemptAndRespond(request, badge.userId(), false, "Badge is inactive");
        }

        TurnstileResponse turnstile = buildingManagerClient.findTurnstile(request.turnstileId()).orElse(null);
        if (turnstile == null) {
            return saveAttemptAndRespond(request, badge.userId(), false, "Turnstile not found");
        }
        if (!turnstile.active()) {
            return saveAttemptAndRespond(request, badge.userId(), false, "Turnstile is inactive");
        }
        if (!turnstile.buildingId().equals(request.buildingId()) || !turnstile.locationId().equals(request.locationId())) {
            return saveAttemptAndRespond(request, badge.userId(), false, "Turnstile does not match building/location");
        }

        boolean permitted = permissionRepository
                .findByUserIdAndBuildingIdAndLocationIdAndActiveTrue(
                        badge.userId(),
                        request.buildingId(),
                        request.locationId()
                )
                .stream()
                .anyMatch(this::isCurrentlyValid);

        if (!permitted) {
            return saveAttemptAndRespond(request, badge.userId(), false, "No active permission for this location");
        }

        return saveAttemptAndRespond(request, badge.userId(), true, "Access granted");
    }

    private boolean isCurrentlyValid(AccessPermission permission) {
        LocalDate today = LocalDate.now();
        boolean startsBeforeOrToday = permission.getValidFrom() == null || !permission.getValidFrom().isAfter(today);
        boolean endsAfterOrToday = permission.getValidTo() == null || !permission.getValidTo().isBefore(today);
        return startsBeforeOrToday && endsAfterOrToday;
    }

    private AccessCheckResponse saveAttemptAndRespond(
            AccessCheckRequest request,
            Long userId,
            boolean granted,
            String reason
    ) {
        AccessAttempt attempt = new AccessAttempt();
        attempt.setBadgeNumber(request.badgeNumber());
        attempt.setUserId(userId);
        attempt.setBuildingId(request.buildingId());
        attempt.setLocationId(request.locationId());
        attempt.setTurnstileId(request.turnstileId());
        attempt.setGranted(granted);
        attempt.setReason(reason);
        attempt.setTimestamp(LocalDateTime.now());
        attemptRepository.save(attempt);

        return new AccessCheckResponse(granted, reason, userId);
    }
}
