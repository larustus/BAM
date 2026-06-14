package com.example.bam.buildingmanager.service;

import com.example.bam.buildingmanager.dto.CreateBuildingRequest;
import com.example.bam.buildingmanager.dto.CreateLocationRequest;
import com.example.bam.buildingmanager.dto.CreateTurnstileRequest;
import com.example.bam.buildingmanager.dto.UpdateBuildingRequest;
import com.example.bam.buildingmanager.dto.UpdateLocationRequest;
import com.example.bam.buildingmanager.dto.UpdateTurnstileRequest;
import com.example.bam.buildingmanager.entity.Building;
import com.example.bam.buildingmanager.entity.Location;
import com.example.bam.buildingmanager.entity.Turnstile;
import com.example.bam.buildingmanager.messaging.LocationEventPublisher;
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
    private final LocationEventPublisher locationEventPublisher;

    public BuildingService(
            BuildingRepository buildingRepository,
            LocationRepository locationRepository,
            TurnstileRepository turnstileRepository,
            LocationEventPublisher locationEventPublisher
    ) {
        this.buildingRepository = buildingRepository;
        this.locationRepository = locationRepository;
        this.turnstileRepository = turnstileRepository;
        this.locationEventPublisher = locationEventPublisher;
    }

    public List<Building> findAllBuildings() {
        return buildingRepository.findAll();
    }

    public Building createBuilding(CreateBuildingRequest request) {
        Building building = new Building();
        building.setName(request.name());
        building.setAddress(request.address());
        Building saved = buildingRepository.save(building);
        locationEventPublisher.publish("BUILDING", saved.getId(), saved.getId(), null);
        return saved;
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
        Location saved = locationRepository.save(location);
        locationEventPublisher.publish("LOCATION", saved.getId(), saved.getBuildingId(), saved.getId());
        return saved;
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
        Turnstile saved = turnstileRepository.save(turnstile);
        locationEventPublisher.publish("TURNSTILE", saved.getId(), saved.getBuildingId(), saved.getLocationId());
        return saved;
    }

    public Turnstile findTurnstile(Long id) {
        return turnstileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Turnstile not found: " + id));
    }

    public Building updateBuilding(Long id, UpdateBuildingRequest request) {
        Building building = findBuilding(id);
        building.setName(request.name());
        building.setAddress(request.address());
        Building saved = buildingRepository.save(building);
        locationEventPublisher.publish("BUILDING", saved.getId(), saved.getId(), null);
        return saved;
    }

    public Location updateLocation(Long id, UpdateLocationRequest request) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Location not found: " + id));
        location.setName(request.name());
        location.setType(request.type());
        Location saved = locationRepository.save(location);
        locationEventPublisher.publish("LOCATION", saved.getId(), saved.getBuildingId(), saved.getId());
        return saved;
    }

    public Turnstile updateTurnstile(Long id, UpdateTurnstileRequest request) {
        Turnstile turnstile = findTurnstile(id);
        if (request.locationId() != null) {
            locationRepository.findById(request.locationId())
                    .orElseThrow(() -> new IllegalArgumentException("Location not found: " + request.locationId()));
            turnstile.setLocationId(request.locationId());
        }
        if (request.name() != null) {
            turnstile.setName(request.name());
        }
        if (request.active() != null) {
            turnstile.setActive(request.active());
        }
        Turnstile saved = turnstileRepository.save(turnstile);
        locationEventPublisher.publish("TURNSTILE", saved.getId(), saved.getBuildingId(), saved.getLocationId());
        return saved;
    }
}
