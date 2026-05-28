package com.example.ImpanoX.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.ImpanoX.model.Skill;
import com.example.ImpanoX.repository.SkillRepo;

@Service
public class SkillService {

    @Autowired
    private SkillRepo skillRepo;

    //4. UPDATE SKILL (Secure)
    public Optional<Skill> updateSkill(String code, Skill skillDetails) {
        Optional<Skill> existingSkillOpt = skillRepo.findByCode(code);

        if (existingSkillOpt.isPresent()) {
            Skill existingSkill = existingSkillOpt.get();

            //Update details
            existingSkill.setName(skillDetails.getName());
            existingSkill.setDescription(skillDetails.getDescription());

            return Optional.of(skillRepo.save(existingSkill));
        }

        return Optional.empty();
    }

    //5. DELETE SKILL (Secure)
    public boolean deleteSkill(String code) {
        Optional<Skill> skillOpt = skillRepo.findByCode(code);

        if (skillOpt.isPresent()) {
            skillRepo.delete(skillOpt.get());
            return true;
        }
        return false;
    }

    //1. GET ALL SKILLS (Scoped to Company)
    public List<Skill> getAllSkills() {
        return skillRepo.findAll();
    }

    //2. SAVE SKILL (Auto-link to Company)
    public Optional<Skill> saveSkill(Skill skill) {
        //Check if skill name exists
        if (skillRepo.existsByName(skill.getName())) {
            return Optional.empty();
        }

        //Generate a code if one wasn't provided
        if (skill.getCode() == null || skill.getCode().isEmpty()) {
            skill.setCode("SK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }

        return Optional.of(skillRepo.save(skill));
    }

    //3. GET SINGLE SKILL (Optional helper)
    public Optional<Skill> getSkillById(UUID id) {
        return skillRepo.findById(id);
    }
}
