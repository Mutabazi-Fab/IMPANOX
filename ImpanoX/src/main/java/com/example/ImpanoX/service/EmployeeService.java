package com.example.ImpanoX.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ImpanoX.model.Employee;
import com.example.ImpanoX.model.EmployeeSkill;
import com.example.ImpanoX.model.Location;
import com.example.ImpanoX.model.LocationType;
import com.example.ImpanoX.model.ProficiencyLevel;
import com.example.ImpanoX.repository.EmployeeRepo;
import com.example.ImpanoX.repository.EmployeeSkillRepo;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeSkillRepo employeeSkillRepo;

    private final EmployeeRepo employeeRepo;
    private final LocationService locationService;

    //Constructor Injection (Best Practice)
    @Autowired
    public EmployeeService(EmployeeRepo employeeRepo,
            LocationService locationService) {
        this.employeeRepo = employeeRepo;
        this.locationService = locationService;
    }

    @Transactional
    public Optional<Employee> saveEmployee(Employee employee) {
        //Validation logic
        if (employee.getId() != null && employeeRepo.existsById(employee.getId())) {
            return Optional.empty();
        }
        if (employee.getCode() != null && employeeRepo.existsByCode(employee.getCode())) {
            return Optional.empty();
        }

        //Save
        Employee savedEmployee = employeeRepo.save(employee);

        return Optional.of(savedEmployee);
    }

    public Optional<Employee> getEmployeeById(UUID id) {
        return employeeRepo.findById(id);
    }

    public List<Employee> getAllEmployees() {
        return employeeRepo.findAll();
    }

    public Optional<Employee> updateEmployee(String code, Employee employeeDetails) {
        Optional<Employee> employeeOptional = employeeRepo.findByCode(code);

        if (!employeeOptional.isPresent()) {
            return Optional.empty();
        }

        Employee employeeToUpdate = employeeOptional.get();

        if (employeeDetails.getFirstName() != null) {
            employeeToUpdate.setFirstName(employeeDetails.getFirstName());
        }
        if (employeeDetails.getLastName() != null) {
            employeeToUpdate.setLastName(employeeDetails.getLastName());
        }
        if (employeeDetails.getLocation() != null) {
            employeeToUpdate.setLocation(employeeDetails.getLocation());
        }
        if (employeeDetails.getEmployeeSkills() != null) {
            employeeToUpdate.setEmployeeSkills(employeeDetails.getEmployeeSkills());
        }
        if (employeeDetails.getRecognition() != null) {
            employeeToUpdate.setRecognition(employeeDetails.getRecognition());
        }
        if (employeeDetails.getEmail() != null) {
            employeeToUpdate.setEmail((employeeDetails.getEmail()));
        }

        Employee updatedEmployee = employeeRepo.save(employeeToUpdate);
        return Optional.of(updatedEmployee);
    }

    public boolean deleteEmployee(String code) {
        Optional<Employee> employeeOptional = employeeRepo.findByCode(code);

        if (!employeeOptional.isPresent()) {
            return false;
        }

        employeeRepo.delete(employeeOptional.get());
        return true;
    }

    public List<Employee> findByEmail(String email) {
        return employeeRepo.findByEmail(email);
    }

    public List<Employee> findByFirstName(String name) {
        return employeeRepo.findByFirstName(name);
    }

    public List<Employee> findByLocationLocationType(LocationType type) {
        return employeeRepo.findByLocationLocationType(type);
    }

    public Boolean existsByEmail(String email) {
        return employeeRepo.existsByEmail(email);
    }

    public Boolean existsByCode(String code) {
        return employeeRepo.existsByCode(code);
    }

    public List<Employee> getAllEmployeesSorted(String field, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(field).descending() : Sort.by(field).ascending();
        return employeeRepo.findAll(sort);
    }

    public Page<Employee> getEmployeesByLocationType(LocationType locationType, Pageable pageable) {
        return employeeRepo.findByLocationLocationType(locationType, pageable);
    }

    public List<Employee> getEmployeesByLocationName(String identifier) {
        Optional<Location> parentLocationOpt = locationService.findByCodeOrName(identifier);

        if (!parentLocationOpt.isPresent()) {
            return new ArrayList<>();
        }

        Location parentLocation = parentLocationOpt.get();

        List<Location> allLocations = new ArrayList<>();
        allLocations.add(parentLocation);

        List<Location> childLocations = locationService.getAllChildLocations(parentLocation);
        allLocations.addAll(childLocations);

        return employeeRepo.findByLocationIn(allLocations);
    }

    //NEW: Search Method
    public List<EmployeeSkill> searchTalent(String skillName, ProficiencyLevel level) {
        return employeeSkillRepo.searchTalent(
                (skillName != null && !skillName.isEmpty()) ? skillName : null,
                level);
    }
}
