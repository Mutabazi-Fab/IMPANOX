package com.example.ImpanoX.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.ImpanoX.model.Employee;
import com.example.ImpanoX.model.Location;
import com.example.ImpanoX.model.LocationType;

public interface EmployeeRepo extends JpaRepository<Employee, UUID> {

    List<Employee> findByEmail(String email);

    List<Employee> findByFirstName(String name);

    List<Employee> findByLocationLocationType(LocationType locationType);

    Boolean existsByEmail(String email);

    Boolean existsByCode(String code);

    Optional<Employee> findByCode(String code);

    List<Employee> findAllByOrderByHireDateDesc();

    List<Employee> findByLocationName(String locationName);

    Page<Employee> findByLocationLocationType(LocationType locationType, Pageable pageable);

    List<Employee> findByLocationIn(List<Location> allLocations);

}
