package com.example.ImpanoX.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.ImpanoX.model.EmployeeSkill;
import com.example.ImpanoX.model.ValidationStatus; // Import Enum
import com.example.ImpanoX.repository.EmployeeSkillRepo;

@Service
public class EmployeeSkillService {

    @Autowired
    private EmployeeSkillRepo employeeSkillRepo;

    //SAVE (Modified to force PENDING)
    public Optional<EmployeeSkill> saveEmployeeSkill(EmployeeSkill empSkill) {
        if (empSkill.getId() != null && employeeSkillRepo.existsById(empSkill.getId())) {
            return Optional.empty();
        }

        //FORCE PENDING STATUS
        empSkill.setStatus(ValidationStatus.PENDING);
        
        EmployeeSkill savedEmployeeSkill = employeeSkillRepo.save(empSkill);
        return Optional.of(savedEmployeeSkill);
    }

    //2. APPROVE (New Admin Logic)
    public Optional<EmployeeSkill> approveEmployeeSkill(String code) {
        Optional<EmployeeSkill> skillOptional = employeeSkillRepo.findByCode(code);

        if (skillOptional.isPresent()) {
            EmployeeSkill skill = skillOptional.get();
            skill.setStatus(ValidationStatus.APPROVED);
            return Optional.of(employeeSkillRepo.save(skill));
        }
        return Optional.empty();
    }

    //3. READ OPERATIONS (New Filtering)
    //Admin: Get all Pending
    public List<EmployeeSkill> getPendingSkills() {
        return employeeSkillRepo.findByStatus(ValidationStatus.PENDING);
    }

    //Public: Get all Approved (General)
    public List<EmployeeSkill> getAllApprovedSkills() {
        return employeeSkillRepo.findByStatus(ValidationStatus.APPROVED);
    }

    //Public Profile: Get Approved for specific Employee
    public List<EmployeeSkill> getApprovedSkillsForEmployee(UUID employeeId) {
        return employeeSkillRepo.findByEmployeeIdAndStatus(employeeId, ValidationStatus.APPROVED);
    }

    //Private Dashboard: Get ALL (Pending/Approved/Rejected) for specific Employee
    public List<EmployeeSkill> getAllSkillsForEmployee(UUID employeeId) {
        return employeeSkillRepo.findByEmployeeId(employeeId);
    }

    
    public Optional<EmployeeSkill> getEmployeeSkillById(UUID id) {
        return employeeSkillRepo.findById(id);
    }

    public List<EmployeeSkill> getAllEmployeeSkills() {
        return employeeSkillRepo.findAll();
    }
    
    public Optional<EmployeeSkill> updateEmployeeSkill(String code, EmployeeSkill skillDetails) {
        
        return Optional.empty(); 
    }

    public boolean deleteEmployeeSkill(String code) {
         Optional<EmployeeSkill> employeeSkillOptional = employeeSkillRepo.findByCode(code);
        if (!employeeSkillOptional.isPresent()) { return false; }
        employeeSkillRepo.delete(employeeSkillOptional.get());
        return true;
    }

    // Helper to find by code (if you don't have it already)
    public Optional<EmployeeSkill> getEmployeeSkillByCode(String code) {
        return employeeSkillRepo.findByCode(code);
    }

    // Helper to save without the "Force Pending" logic (since we handle status manually in upload)
    public EmployeeSkill saveRaw(EmployeeSkill skill) {
        return employeeSkillRepo.save(skill);
    }
}
