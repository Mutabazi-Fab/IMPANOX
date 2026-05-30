package com.example.ImpanoX.controller;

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
import org.springframework.web.bind.annotation.RestController;

import com.example.ImpanoX.model.Recognition;
import com.example.ImpanoX.service.RecognitionService;

@RestController
@RequestMapping("/api/recognitions")
public class RecognitionController {

    @Autowired
    private RecognitionService recognitionService;


    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> createRecognition(@RequestBody Recognition recognition) {


        String status = recognitionService.saveRecognition(recognition);

        switch (status) {
            case "SAVED":

                return new ResponseEntity<>("Recognition created.", HttpStatus.CREATED);

            case "EMPLOYEE_NOT_FOUND":
                return new ResponseEntity<>("Employee not found. You must provide a valid employee ID.", HttpStatus.NOT_FOUND);

            case "EMPLOYEE_ID_NULL":
                return new ResponseEntity<>("You must provide an 'employee' object with an 'id'.", HttpStatus.BAD_REQUEST);

            case "EMPLOYEE_HAS_RECOGNITION":
                return new ResponseEntity<>("This employee already has a recognition.", HttpStatus.CONFLICT);

            case "CODE_CONFLICT":
                return new ResponseEntity<>("A recognition with this 'code' already exists.", HttpStatus.CONFLICT);

            default:
                return new ResponseEntity<>("An unknown error occurred.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Recognition> getRecognitionById(@PathVariable UUID id) {

        Optional<Recognition> recognitionOptional = recognitionService.getRecognitionById(id);

        if (recognitionOptional.isPresent()) {
            return new ResponseEntity<>(recognitionOptional.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Recognition>> getAllRecognitions() {

        List<Recognition> recognitions = recognitionService.getAllRecognitions();
        return new ResponseEntity<>(recognitions, HttpStatus.OK);
    }


    @PutMapping(value = "/{code}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Recognition> updateRecognition(@PathVariable String code, @RequestBody Recognition recognitionDetails) {

        Optional<Recognition> updatedRecognition = recognitionService.updateRecognition(code, recognitionDetails);

        if (updatedRecognition.isPresent()) {
            return new ResponseEntity<>(updatedRecognition.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteRecognition(@PathVariable String code) {

        boolean wasDeleted = recognitionService.deleteRecognition(code);

        if (wasDeleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}

