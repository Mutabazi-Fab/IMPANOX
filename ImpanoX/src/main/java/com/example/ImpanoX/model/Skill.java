package com.example.ImpanoX.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "skill")
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    private String code;

    private String description;

    @Enumerated(EnumType.STRING)
    private SkillType category;

    @Column(name = "is_core", nullable = false)
    private Boolean isCore;

    @OneToMany(mappedBy = "skill")
    private List<EmployeeSkill> employeeSkills = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsCore() {
        return isCore;
    }

    public void setIsCore(Boolean isCore) {
        this.isCore = isCore;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public SkillType getCategory() {
        return category;
    }

    public void setCategory(SkillType category) {
        this.category = category;
    }

    public List<EmployeeSkill> getEmployeeSkills() {
        return employeeSkills;
    }

    public void setEmployeeSkills(List<EmployeeSkill> employeeSkills) {
        this.employeeSkills = employeeSkills;
    }

    public Skill(UUID id, String name, String code, String description, SkillType category, Boolean isCore,
            List<EmployeeSkill> employeeSkills) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.category = category;
        this.isCore = isCore;
        this.employeeSkills = employeeSkills;
    }

    public Skill() {
    }
}
