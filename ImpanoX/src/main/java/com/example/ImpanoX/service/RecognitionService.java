package com.example.ImpanoX.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.ImpanoX.model.Recognition;
import com.example.ImpanoX.repository.EmployeeRepo;
import com.example.ImpanoX.repository.RecognitionRepo;

@Service
public class RecognitionService {

    @Autowired
    private RecognitionRepo recognitionRepo;

    @Autowired
    private EmployeeRepo employeeRepo;

    public String saveRecognition(Recognition recognition) {

        if (recognition.getEmployee() == null || recognition.getEmployee().getId() == null) {
            return "EMPLOYEE_ID_NULL";
        }

        UUID employeeId = recognition.getEmployee().getId();
        if (!employeeRepo.existsById(employeeId)) {
            return "EMPLOYEE_NOT_FOUND";
        }

        if (recognitionRepo.existsByEmployeeId(employeeId)) {
            return "EMPLOYEE_HAS_RECOGNITION";
        }


        if (recognitionRepo.existsByCode(recognition.getCode())) {
            return "CODE_CONFLICT";
        }

        recognition.setEmployee(employeeRepo.findById(employeeId).get());

        recognitionRepo.save(recognition);
        return "SAVED";
    }

    public Optional<Recognition> getRecognitionById(UUID id) {
        return recognitionRepo.findById(id);
    }

    public List<Recognition> getAllRecognitions() {
        return recognitionRepo.findAll();
    }


    public Optional<Recognition> updateRecognition(String code, Recognition recognitionDetails) {
        Optional<Recognition> recognitionOptional = recognitionRepo.findByCode(code);

        if (!recognitionOptional.isPresent()) {
            return Optional.empty();
        }

        Recognition recognitionToUpdate = recognitionOptional.get();

        recognitionToUpdate.setDescription(recognitionDetails.getDescription());
        recognitionToUpdate.setDateAwarded(recognitionDetails.getDateAwarded());
        recognitionToUpdate.setAwardedBy(recognitionDetails.getAwardedBy());
        recognitionToUpdate.setCode(recognitionDetails.getCode());

        Recognition updatedRecognition = recognitionRepo.save(recognitionToUpdate);
        return Optional.of(updatedRecognition);
    }

    public boolean deleteRecognition(String code) {
        Optional<Recognition> recognitionOptional = recognitionRepo.findByCode(code);

        if (!recognitionOptional.isPresent()) {
            return false;
        }

        recognitionRepo.delete(recognitionOptional.get());
        return true;
    }
}


