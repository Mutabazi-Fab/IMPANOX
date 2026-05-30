package com.example.ImpanoX.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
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
import org.springframework.web.multipart.MultipartFile;

import com.example.ImpanoX.model.EmployeeSkill;
import com.example.ImpanoX.model.ValidationStatus;
import com.example.ImpanoX.service.EmployeeSkillService;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import java.net.MalformedURLException;
// ... existing imports

@RestController
@RequestMapping("/api/employee-skills")
public class EmployeeSkillController {

    @Autowired
    private EmployeeSkillService employeeSkillService;

    // --- 1. CREATE (Public/Employee) ---
    // The Service will now force the status to PENDING automatically.
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmployeeSkill> createEmployeeSkill(@RequestBody EmployeeSkill employeeSkill) {
        Optional<EmployeeSkill> savedSkillOptional = employeeSkillService.saveEmployeeSkill(employeeSkill);

        if (savedSkillOptional.isPresent()) {
            return new ResponseEntity<>(savedSkillOptional.get(), HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
    }

    // --- 2. PUBLIC READ (Approved Only) ---
    // Returns ONLY approved skills. Safe for public listing.
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmployeeSkill>> getAllApprovedSkills() {
        List<EmployeeSkill> skills = employeeSkillService.getAllApprovedSkills();
        return new ResponseEntity<>(skills, HttpStatus.OK);
    }

    // New: Get public (approved) skills for a specific employee
    @GetMapping(value = "/employee/{employeeId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<EmployeeSkill>> getSkillsByEmployee(@PathVariable UUID employeeId) {
        List<EmployeeSkill> skills = employeeSkillService.getApprovedSkillsForEmployee(employeeId);
        return ResponseEntity.ok(skills);
    }

    // --- 4. ADMIN ACTIONS (Secured) ---

    // Admin Only: See what is waiting for approval
    @GetMapping("/pending")
    public ResponseEntity<List<EmployeeSkill>> getPendingSkills() {
        return ResponseEntity.ok(employeeSkillService.getPendingSkills());
    }

    // Admin Only: Approve a specific skill
    @PutMapping("/{code}/approve")
    public ResponseEntity<EmployeeSkill> approveSkill(@PathVariable String code) {
        Optional<EmployeeSkill> approvedSkill = employeeSkillService.approveEmployeeSkill(code);

        return approvedSkill.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // --- 5. STANDARD OPERATIONS (Existing) ---

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmployeeSkill> getEmployeeSkillById(@PathVariable UUID id) {
        Optional<EmployeeSkill> skillOptional = employeeSkillService.getEmployeeSkillById(id);
        return skillOptional.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping(value = "/{code}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmployeeSkill> updateEmployeeSkill(@PathVariable String code,
            @RequestBody EmployeeSkill skillDetails) {
        Optional<EmployeeSkill> updatedSkillOptional = employeeSkillService.updateEmployeeSkill(code, skillDetails);

        if (updatedSkillOptional.isPresent()) {
            return ResponseEntity.ok(updatedSkillOptional.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteEmployeeSkill(@PathVariable String code) {
        boolean wasDeleted = employeeSkillService.deleteEmployeeSkill(code);

        if (wasDeleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping(value = "/{code}/evidence", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadEvidence(
            @PathVariable String code,
            @RequestParam("file") MultipartFile file) {

        try {
            // 1. Find the skill
            Optional<EmployeeSkill> skillOpt = employeeSkillService.getEmployeeSkillByCode(code); // You might need to
                                                                                                  // add getByCode to
                                                                                                  // Service if missing
            if (skillOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            EmployeeSkill skill = skillOpt.get();

            // 2. Prepare Storage Logic (Option A: Local Folder)
            String folder = "uploads/evidence/";
            Path uploadPath = Paths.get(folder);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 3. Generate Unique Filename (prevents overwriting)
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(filename);

            // 4. Save File
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // 5. Update Database
            skill.setEvidencePath(folder + filename);
            // Re-submit for approval if it was rejected previously?
            skill.setStatus(ValidationStatus.PENDING);

            employeeSkillService.saveRaw(skill); // We need a simple save method

            return ResponseEntity.ok("Evidence uploaded successfully.");

        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Could not upload file: " + e.getMessage());
        }
    }

    @GetMapping("/{code}/evidence")
    public ResponseEntity<Resource> getEvidence(@PathVariable String code) {
        try {
            // 1. Find the skill info
            Optional<EmployeeSkill> skillOpt = employeeSkillService.getEmployeeSkillByCode(code);
            if (skillOpt.isEmpty())
                return ResponseEntity.notFound().build();

            EmployeeSkill skill = skillOpt.get();

            // ---------------------------

            String pathStr = skill.getEvidencePath();
            if (pathStr == null || pathStr.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Path filePath = Paths.get(pathStr).toAbsolutePath().normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                String contentType = Files.probeContentType(filePath);
                if (contentType == null)
                    contentType = "application/octet-stream";

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
