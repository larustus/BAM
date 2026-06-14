package com.example.bam.buildingmanager.service;

import com.example.bam.buildingmanager.dto.CreateBuildingRequest;
import com.example.bam.buildingmanager.dto.CreateLocationRequest;
import com.example.bam.buildingmanager.dto.CreateTurnstileRequest;
import com.example.bam.buildingmanager.entity.Building;
import com.example.bam.buildingmanager.entity.Location;
import com.example.bam.buildingmanager.entity.Turnstile;
import com.example.bam.buildingmanager.repository.BuildingRepository;
import com.example.bam.buildingmanager.repository.LocationRepository;
import com.example.bam.buildingmanager.repository.TurnstileRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final LocationRepository locationRepository;
    private final TurnstileRepository turnstileRepository;

    public BuildingService(
            BuildingRepository buildingRepository,
            LocationRepository locationRepository,
            TurnstileRepository turnstileRepository
    ) {
        this.buildingRepository = buildingRepository;
        this.locationRepository = locationRepository;
        this.turnstileRepository = turnstileRepository;
    }

    public List<Building> findAllBuildings() {
        return buildingRepository.findAll();
    }

    public Building createBuilding(CreateBuildingRequest request) {
        Building building = new Building();
        building.setName(request.name());
        building.setAddress(request.address());
        return buildingRepository.save(building);
    }

    public Building findBuilding(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Building not found: " + id));
    }

    public Location createLocation(Long buildingId, CreateLocationRequest request) {
        findBuilding(buildingId);
        Location location = new Location();
        location.setBuildingId(buildingId);
        location.setName(request.name());
        location.setType(request.type());
        return locationRepository.save(location);
    }

    public Turnstile createTurnstile(Long buildingId, CreateTurnstileRequest request) {
        findBuilding(buildingId);
        locationRepository.findById(request.locationId())
                .orElseThrow(() -> new IllegalArgumentException("Location not found: " + request.locationId()));

        Turnstile turnstile = new Turnstile();
        turnstile.setBuildingId(buildingId);
        turnstile.setLocationId(request.locationId());
        turnstile.setName(request.name());
        turnstile.setActive(request.active() == null || request.active());
        return turnstileRepository.save(turnstile);
    }

    public Turnstile findTurnstile(Long id) {
        return turnstileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Turnstile not found: " + id));
    }
}
