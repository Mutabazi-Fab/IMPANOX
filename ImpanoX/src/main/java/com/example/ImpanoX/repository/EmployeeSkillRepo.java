package com.example.ImpanoX.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.ImpanoX.model.EmployeeSkill;
import com.example.ImpanoX.model.ProficiencyLevel;
import com.example.ImpanoX.model.ValidationStatus;

public interface EmployeeSkillRepo extends JpaRepository<EmployeeSkill, UUID> {
    List<EmployeeSkill> findByEmployeeId(UUID employeeId);

    List<EmployeeSkill> findBySkillName(String skillName);

    List<EmployeeSkill> findByProficiencyLevel(String level);

    Boolean existsByEmployeeIdAndSkillId(UUID employeeId, UUID skillId);
    // Boolean existsByCode(String code);

    Optional<EmployeeSkill> findByCode(String code);

    Optional<EmployeeSkill> existsByCode(String code);

    String deleteByCode(String code);

    List<EmployeeSkill> findByEmployeeIdOrderByAcquisitionDateDesc(UUID employeeId);

    Page<EmployeeSkill> findByEmployeeId(UUID employeeId, Pageable pageable);

    //1. For Admin Dashboard: Find everything with a specific status (e.g.,
    //PENDING)
    List<EmployeeSkill> findByStatus(ValidationStatus status);

    //2. For Public Profiles: Find an employee's skills ONLY if they match a status
    //(e.g., APPROVED)
    List<EmployeeSkill> findByEmployeeIdAndStatus(UUID employeeId, ValidationStatus status);

    //NEW: Search for Talents
    @Query("SELECT es FROM EmployeeSkill es " +
            "WHERE (:skillName IS NULL OR LOWER(es.skill.name) LIKE LOWER(CONCAT('%', :skillName, '%'))) " +
            "AND (:level IS NULL OR es.proficiencyLevel = :level)")
    List<EmployeeSkill> searchTalent(
            @Param("skillName") String skillName,
            @Param("level") ProficiencyLevel level);
}
