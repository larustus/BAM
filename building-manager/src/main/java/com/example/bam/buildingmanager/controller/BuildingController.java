package com.example.bam.buildingmanager.controller;

import com.example.bam.buildingmanager.dto.CreateBuildingRequest;
import com.example.bam.buildingmanager.dto.CreateLocationRequest;
import com.example.bam.buildingmanager.dto.CreateTurnstileRequest;
import com.example.bam.buildingmanager.dto.UpdateBuildingRequest;
import com.example.bam.buildingmanager.dto.UpdateLocationRequest;
import com.example.bam.buildingmanager.dto.UpdateTurnstileRequest;
import com.example.bam.buildingmanager.entity.Building;
import com.example.bam.buildingmanager.entity.Location;
import com.example.bam.buildingmanager.entity.Turnstile;
import com.example.bam.buildingmanager.service.BuildingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BuildingController {

    private final BuildingService buildingService;

    public BuildingController(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    @GetMapping("/buildings")
    public List<Building> getBuildings() {
        return buildingService.findAllBuildings();
    }

    @PostMapping("/buildings")
    @ResponseStatus(HttpStatus.CREATED)
    public Building createBuilding(@RequestBody CreateBuildingRequest request) {
        return buildingService.createBuilding(request);
    }

    @GetMapping("/buildings/{id}")
    public Building getBuilding(@PathVariable Long id) {
        return buildingService.findBuilding(id);
    }

    @PutMapping("/buildings/{id}")
    public Building updateBuilding(@PathVariable Long id, @RequestBody UpdateBuildingRequest request) {
        return buildingService.updateBuilding(id, request);
    }

    @PostMapping("/buildings/{id}/locations")
    @ResponseStatus(HttpStatus.CREATED)
    public Location createLocation(@PathVariable Long id, @RequestBody CreateLocationRequest request) {
        return buildingService.createLocation(id, request);
    }

    @PutMapping("/locations/{id}")
    public Location updateLocation(@PathVariable Long id, @RequestBody UpdateLocationRequest request) {
        return buildingService.updateLocation(id, request);
    }

    @PostMapping("/buildings/{id}/turnstiles")
    @ResponseStatus(HttpStatus.CREATED)
    public Turnstile createTurnstile(@PathVariable Long id, @RequestBody CreateTurnstileRequest request) {
        return buildingService.createTurnstile(id, request);
    }

    @GetMapping("/turnstiles/{id}")
    public Turnstile getTurnstile(@PathVariable Long id) {
        return buildingService.findTurnstile(id);
    }

    @PutMapping("/turnstiles/{id}")
    public Turnstile updateTurnstile(@PathVariable Long id, @RequestBody UpdateTurnstileRequest request) {
        return buildingService.updateTurnstile(id, request);
    }
}
