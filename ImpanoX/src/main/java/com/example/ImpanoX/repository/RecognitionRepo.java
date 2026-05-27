package com.example.ImpanoX.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ImpanoX.model.Recognition;

public interface RecognitionRepo extends JpaRepository<Recognition, UUID>{
    List<Recognition> findByEmployeeId(UUID employeeId);
    List<Recognition> findByDateAwardedAfter(LocalDate date);

    Boolean existsByEmployeeId(UUID employeeId);

    String deleteByCode(String code);

    Optional<Recognition> findByCode(String code);

    boolean existsByCode(String code);

    List<Recognition> findByOrderByDateAwardedDesc();

    Page<Recognition> findByEmployeeId(UUID employeeId, Pageable pageable);
}

