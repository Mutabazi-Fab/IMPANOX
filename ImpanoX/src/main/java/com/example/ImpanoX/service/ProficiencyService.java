package com.example.ImpanoX.service;

import com.example.ImpanoX.model.ProficiencyLevel;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProficiencyService {

    public List<Map<String, String>> getAllProficiencyLevels() {
        return Arrays.stream(ProficiencyLevel.values())
                .map(level -> Map.of(
                        "key", level.name(),
                        "label", level.getLabel(),
                        "definition", level.getDefinition()
                ))
                .collect(Collectors.toList());
    }
}
