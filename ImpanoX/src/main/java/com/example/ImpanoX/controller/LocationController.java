package com.example.ImpanoX.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.ImpanoX.model.Location;
import com.example.ImpanoX.model.LocationType;
import com.example.ImpanoX.service.LocationService;

@RestController
@RequestMapping(value = "/api/locations")
public class LocationController {

    @Autowired
    private LocationService locationService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Location> createLocation(@RequestBody Location location) {
        Optional<Location> savedLocation = locationService.saveLocation(location);

        if (savedLocation.isPresent()) {
            return new ResponseEntity<>(savedLocation.get(), HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Location> getLocationById(@PathVariable UUID id) {
        Optional<Location> location = locationService.getLocationById(id);

        if (location.isPresent()) {
            return new ResponseEntity<>(location.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Location> getAllLocations() {
        return locationService.getAllLocations();
    }


    @PutMapping(value = "/{code}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Location> updateLocation(@PathVariable String code, @RequestBody Location locationDetails) {
        Optional<Location> updatedLocation = locationService.updateLocation(code, locationDetails);

        if (updatedLocation.isPresent()) {
            return new ResponseEntity<>(updatedLocation.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteLocation(@PathVariable String code) {
        String wasDeleted = locationService.deleteLocation(code);

        if (wasDeleted != null) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping(value = "/by-type-sorted", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Location>> getSortedLocationsByType(@RequestParam LocationType locationType) {
        List<Location> locations = locationService.getLocationsByTypeSorted(locationType);
        return ResponseEntity.ok(locations);
    }


    @GetMapping(value = "/by-type-paginated", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<Location>> getPaginatedLocationsByType(
            @RequestParam LocationType locationType,
            Pageable pageable) {
        Page<Location> page = locationService.getLocationsByTypePaginated(locationType, pageable);
        return ResponseEntity.ok(page);
    }


    // Get direct children of a location (For Cascading Dropdowns)
    @GetMapping(value = "/children/{parentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Location>> getLocationChildren(@PathVariable UUID parentId) {
        List<Location> children = locationService.getChildren(parentId);
        return ResponseEntity.ok(children);
    }

    @GetMapping("/provinces")
    public ResponseEntity<List<Location>> getProvinces() {
        return ResponseEntity.ok(locationService.getRootLocations());
    }

    @GetMapping("/{parentId}/children")
    public ResponseEntity<List<Location>> getChildren(@PathVariable UUID parentId) {
        List<Location> children = locationService.getChildren(parentId);
        if (children.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(children);
    }
}


