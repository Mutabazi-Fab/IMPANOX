package com.example.ImpanoX.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ImpanoX.model.Skill;

public interface SkillRepo extends JpaRepository<Skill, UUID> {
    List<Skill> findByNameContainingIgnoreCase(String name);

    List<Skill> findByIsCoreFalse();

    List<Skill> findByCategory(String category);

    Boolean existsByName(String name);

    Optional<Skill> findByCode(String code);

    boolean existsByCode(String code);

    List<Skill> findByIsCoreFalseOrderByNameAsc();

    Page<Skill> findByCategory(String category, Pageable pageable);

    Page<Skill> findAll(Pageable pageable);

}
