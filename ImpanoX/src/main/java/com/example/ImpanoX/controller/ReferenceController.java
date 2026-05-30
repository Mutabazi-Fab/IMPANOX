package com.example.ImpanoX.controller;

import com.example.ImpanoX.service.ProficiencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/references") // Good practice to group static data endpoints
public class ReferenceController {

    private final ProficiencyService proficiencyService;

    @Autowired
    public ReferenceController(ProficiencyService proficiencyService) {
        this.proficiencyService = proficiencyService;
    }

    @GetMapping("/proficiency-levels")
    public ResponseEntity<List<Map<String, String>>> getProficiencyLevels() {
        List<Map<String, String>> levels = proficiencyService.getAllProficiencyLevels();
        return ResponseEntity.ok(levels);
    }
}
