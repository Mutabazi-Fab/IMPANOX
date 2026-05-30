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
import com.example.ImpanoX.model.EmployeeSkill;
import com.example.ImpanoX.model.ProficiencyLevel;

import com.example.ImpanoX.model.Employee;
import com.example.ImpanoX.model.LocationType;
import com.example.ImpanoX.service.EmployeeService;

@RestController
@RequestMapping(value = "/api/employees")
public class EmployeeController {

  @Autowired
  private EmployeeService employeeService;

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {

    Optional<Employee> savedEmployeeOptional = employeeService.saveEmployee(employee);

    if (savedEmployeeOptional.isPresent()) {
      return new ResponseEntity<>(savedEmployeeOptional.get(), HttpStatus.CREATED);
    } else {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    }
  }

  @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Employee> findEmployeeByCode(@PathVariable UUID id) {
    Optional<Employee> employeeOptional = employeeService.getEmployeeById(id);

    if (employeeOptional.isPresent()) {
      return new ResponseEntity<>(employeeOptional.get(), HttpStatus.OK);
    } else {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping
  public List<Employee> getAllEmployees() {
    return employeeService.getAllEmployees();
  }

  @PutMapping(value = "/{code}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Employee> updateEmployee(@PathVariable String code, @RequestBody Employee employee) {
    Optional<Employee> updatedEmployeeOptional = employeeService.updateEmployee(code, employee);

    if (updatedEmployeeOptional.isPresent()) {
      return ResponseEntity.ok(updatedEmployeeOptional.get());
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  @DeleteMapping("/{code}")
  public ResponseEntity<Void> deleteEmployee(@PathVariable String code) {
    boolean wasDeleted = employeeService.deleteEmployee(code);

    if (wasDeleted) {
      return ResponseEntity.noContent().build();
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  @GetMapping("/by-first-name/{name}")
  public ResponseEntity<List<Employee>> getEmployeesByFirstName(@PathVariable String name) {
    return ResponseEntity.ok(employeeService.findByFirstName(name));
  }

  @GetMapping("/by-email/{email}")
  public ResponseEntity<List<Employee>> getEmployeesByEmail(@PathVariable String email) {
    return ResponseEntity.ok(employeeService.findByEmail(email));
  }

  @GetMapping("/by-location-type/{type}")
  public ResponseEntity<List<Employee>> getEmployeesByLocationType(@PathVariable LocationType type) {
    return ResponseEntity.ok(employeeService.findByLocationLocationType(type));
  }

  @GetMapping("/exists/by-code/{code}")
  public ResponseEntity<Boolean> employeeExistsByCode(@PathVariable String code) {
    return ResponseEntity.ok(employeeService.existsByCode(code));
  }

  @GetMapping("/exists/by-email/{email}")
  public ResponseEntity<Boolean> employeeExistsByEmail(@PathVariable String email) {
    return ResponseEntity.ok(employeeService.existsByEmail(email));
  }

  @GetMapping("/sorted")
  public ResponseEntity<List<Employee>> getAllEmployeesSorted(
      @RequestParam(defaultValue = "hireDate") String sortBy,
      @RequestParam(defaultValue = "desc") String direction) {
    return ResponseEntity.ok(employeeService.getAllEmployeesSorted(sortBy, direction));
  }

  @GetMapping("/paginated/by-location-type")
  public ResponseEntity<Page<Employee>> getEmployeesByLocationTypePaginated(
      @RequestParam LocationType locationType,
      Pageable pageable) {

    Page<Employee> employeePage = employeeService.getEmployeesByLocationType(locationType, pageable);
    return ResponseEntity.ok(employeePage);
  }

  @GetMapping("/by-location-name/{locationName}")
  public ResponseEntity<List<Employee>> getEmployeesByLocationName(@PathVariable String locationName) {
    List<Employee> employees = employeeService.getEmployeesByLocationName(locationName);
    if (employees.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(employees);
  }

  @GetMapping("/search")
  public ResponseEntity<List<EmployeeSkill>> searchTalent(
      @RequestParam(required = false) String skill,
      @RequestParam(required = false) ProficiencyLevel level) {

    List<EmployeeSkill> results = employeeService.searchTalent(skill, level);

    if (results.isEmpty()) {
      return ResponseEntity.noContent().build();
    }
    return ResponseEntity.ok(results);
  }

}
