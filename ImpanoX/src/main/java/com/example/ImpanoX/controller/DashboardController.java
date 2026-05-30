package com.example.ImpanoX.controller;

import com.example.ImpanoX.repository.EmployeeRepo;
import com.example.ImpanoX.repository.EmployeeSkillRepo;
import com.example.ImpanoX.model.ValidationStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired private EmployeeRepo employeeRepo;
    @Autowired private EmployeeSkillRepo skillRepo;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        Map<String, Long> stats = new HashMap<>();
        
        // 1. Total Employees
        stats.put("totalEmployees", employeeRepo.count());
        
        // 2. Pending Reviews
        stats.put("pendingVerifications", (long) skillRepo.findByStatus(ValidationStatus.PENDING).size());
        
        // 3. Departments (Hardcoded for now as Location logic is complex, or use LocationRepo count)
        stats.put("totalDepartments", 4L); 

        return ResponseEntity.ok(stats);
    }
}
