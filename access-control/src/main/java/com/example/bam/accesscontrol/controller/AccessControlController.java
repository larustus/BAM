package com.example.bam.accesscontrol.controller;

import com.example.bam.accesscontrol.dto.AccessCheckRequest;
import com.example.bam.accesscontrol.dto.AccessCheckResponse;
import com.example.bam.accesscontrol.dto.CreatePermissionRequest;
import com.example.bam.accesscontrol.entity.AccessAttempt;
import com.example.bam.accesscontrol.entity.AccessPermission;
import com.example.bam.accesscontrol.service.AccessControlService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccessControlController {

    private final AccessControlService accessControlService;

    public AccessControlController(AccessControlService accessControlService) {
        this.accessControlService = accessControlService;
    }

    @PostMapping("/permissions")
    @ResponseStatus(HttpStatus.CREATED)
    public AccessPermission createPermission(@RequestBody CreatePermissionRequest request) {
        return accessControlService.createPermission(request);
    }

    @GetMapping("/permissions/user/{userId}")
    public List<AccessPermission> getPermissionsForUser(@PathVariable Long userId) {
        return accessControlService.findPermissionsForUser(userId);
    }

    @PostMapping("/access/check")
    public AccessCheckResponse checkAccess(@RequestBody AccessCheckRequest request) {
        return accessControlService.checkAccess(request);
    }

    @GetMapping("/access-attempts")
    public List<AccessAttempt> getAccessAttempts() {
        return accessControlService.findAllAttempts();
    }
}
