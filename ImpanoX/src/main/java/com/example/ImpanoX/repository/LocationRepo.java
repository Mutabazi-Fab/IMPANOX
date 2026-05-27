package com.example.ImpanoX.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ImpanoX.model.Location;
import com.example.ImpanoX.model.LocationType;

public interface LocationRepo extends JpaRepository<Location, UUID> {

    Optional<Location> findByCode(String code);

    boolean existsByCode(String code);

    List<Location> findByLocationTypeOrderByNameAsc(LocationType locationType);

    Page<Location> findByLocationType(LocationType locationType, Pageable pageable);

    Optional<Location> findByName(String name);

    List<Location> findByParent(Location parent);

    List<Location> findByParentIdIsNull();

    List<Location> findByParentId(UUID parentId);
}


