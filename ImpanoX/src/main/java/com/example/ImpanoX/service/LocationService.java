package com.example.ImpanoX.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.ImpanoX.model.Employee;
import com.example.ImpanoX.model.Location;
import com.example.ImpanoX.model.LocationType;
import com.example.ImpanoX.repository.LocationRepo;

@Service
public class LocationService {

    @Autowired
    private LocationRepo locationRepo;

    // Get Provinces (Start of the chain)
    public List<Location> getRootLocations() {
        return locationRepo.findByParentIdIsNull();
    }

    // Helper to validate a location exists
    public boolean exists(UUID id) {
        return locationRepo.existsById(id);
    }

    public Optional<Location> saveLocation(Location location) {

        if ((location.getId() != null && locationRepo.existsById(location.getId())) ||
                (location.getCode() != null && locationRepo.existsByCode(location.getCode()))) {
            return Optional.empty();
        }

        Location savedLocation = locationRepo.save(location);
        return Optional.of(savedLocation);
    }

    public Optional<Location> getLocationById(UUID id) {
        return locationRepo.findById(id);
    }

    public List<Location> getAllLocations() {
        return locationRepo.findAll();
    }

    public Optional<Location> updateLocation(String code, Location locationDetails) {
        Optional<Location> locationOptional = locationRepo.findByCode(code);

        if (!locationOptional.isPresent()) {
            return Optional.empty();
        }

        Location locationToUpdate = locationOptional.get();

        if (locationDetails.getName() != null) {
            locationToUpdate.setName(locationDetails.getName());
        }
        if (locationDetails.getCode() != null) {
            locationToUpdate.setCode(locationDetails.getCode());
        }
        if (locationDetails.getLocationType() != null) {
            locationToUpdate.setLocationType(locationDetails.getLocationType());
        }

        locationToUpdate.setParent(locationDetails.getParent());

        Location updatedLocation = locationRepo.save(locationToUpdate);
        return Optional.of(updatedLocation);
    }

    @org.springframework.transaction.annotation.Transactional
    public String deleteLocation(String code) {
        Optional<Location> locationOptional = locationRepo.findByCode(code);

        if (!locationOptional.isPresent()) {
            return "NOT_FOUND";
        }

        Location location = locationOptional.get();

        //1. DETACH EMPLOYEES: Set their location to null so they are not deleted
        for (Employee emp : location.getEmployees()) {
            emp.setLocation(null);
        }

        //2. DETACH CHILD LOCATIONS: Set their parent to null to prevent mass-hierarchy deletion
        List<Location> children = locationRepo.findByParent(location);
        for (Location child : children) {
            child.setParent(null);
        }

        try {
            locationRepo.delete(location);
            return "DELETED";
        } catch (DataIntegrityViolationException e) {
            //This is a fallback in case other hidden relationships exist
            return "CONFLICT";
        }
    }

    public List<Location> getLocationsByTypeSorted(LocationType locationType) {
        return locationRepo.findByLocationTypeOrderByNameAsc(locationType);
    }

    public Page<Location> getLocationsByTypePaginated(LocationType locationType, Pageable pageable) {
        return locationRepo.findByLocationType(locationType, pageable);
    }

    public Optional<Location> findByName(String name) {
        return locationRepo.findByName(name);
    }

    public Optional<Location> findByCodeOrName(String identifier) {
        Optional<Location> byCode = locationRepo.findByCode(identifier);
        if (byCode.isPresent()) {
            return byCode;
        }
        return locationRepo.findByName(identifier);
    }

    public List<Location> getAllChildLocations(Location parent) {
        List<Location> allChildren = new ArrayList<>();
        findAllChildrenRecursive(parent, allChildren);
        return allChildren;
    }

    private void findAllChildrenRecursive(Location parent, List<Location> allChildren) {
        List<Location> directChildren = locationRepo.findByParent(parent);

        for (Location child : directChildren) {
            allChildren.add(child);
            findAllChildrenRecursive(child, allChildren);
        }
    }

    public List<Location> getChildren(UUID parentId) {
        //1.Find the parent entity first
        Optional<Location> parentOpt = locationRepo.findById(parentId);

        if (parentOpt.isPresent()) {
            //2. Return its direct children
            return locationRepo.findByParent(parentOpt.get());
        } else {
            return new ArrayList<>();
        }
    }
}
