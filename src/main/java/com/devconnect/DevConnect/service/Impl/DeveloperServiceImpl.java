package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.DeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public DeveloperServiceImpl(DeveloperRepository developers, SkillRepository skills) {
        this.developers = developers;
        this.skills = skills;
    }

    @Override public List<DeveloperResponseDTO> getAllDevelopers() {
        return developers.findAll().stream().map(DeveloperResponseDTO::from).toList();
    }
    @Override public DeveloperResponseDTO getDeveloperById(Long id) {
        return DeveloperResponseDTO.from(developers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Developer " + id + " not found")));
    }
    @Override public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developers.getDeveloperBySkill(skill).stream().map(DeveloperResponseDTO::from).toList();
    }
    @Override public DeveloperResponseDTO createDeveloper(DeveloperRequestDTO request) {
        ensureNoDuplicate(request.email(), request.phoneNumber(), null);
        Developer developer = new Developer();
        apply(developer, request);
        return DeveloperResponseDTO.from(developers.save(developer));
    }
    @Override public DeveloperResponseDTO replaceDeveloper(Long id, DeveloperRequestDTO request) {
        Developer developer = developers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Developer " + id + " not found"));
        ensureNoDuplicate(request.email(), request.phoneNumber(), id);
        apply(developer, request);
        return DeveloperResponseDTO.from(developers.save(developer));
    }
    @Override public DeveloperResponseDTO updateDeveloper(Long id, DeveloperPatchRequestDTO patch) {
        Developer d = developers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Developer " + id + " not found"));
        if (patch.hasName()) d.setName(requiredText(patch.getName(), "name"));
        if (patch.hasEmail()) { String value = requiredText(patch.getEmail(), "email"); ensureNoDuplicate(value, d.getPhoneNumber(), id); d.setEmail(value); }
        if (patch.hasPhoneNumber()) { String value = requiredText(patch.getPhoneNumber(), "phoneNumber"); ensureNoDuplicate(d.getEmail(), value, id); d.setPhoneNumber(value); }
        if (patch.hasBio()) d.setBio(requiredText(patch.getBio(), "bio"));
        if (patch.hasGithubUrl()) d.setGitHubURL(patch.getGithubUrl());
        if (patch.hasLinkedInUrl()) d.setLinkedInURL(patch.getLinkedInUrl());
        if (patch.hasYearsOfExperience()) d.setYearsOfExperience(patch.getYearsOfExperience());
        if (patch.hasSkillIds()) d.setSkills(resolveSkills(patch.getSkillIds()));
        return DeveloperResponseDTO.from(developers.save(d));
    }
    private void apply(Developer d, DeveloperRequestDTO r) {
        if (blank(r.name()) || blank(r.email()) || blank(r.phoneNumber()) || blank(r.bio()))
            throw new InvalidPatchException("name, email, phoneNumber and bio are required and cannot be blank");
        d.setName(r.name()); d.setEmail(r.email()); d.setPhoneNumber(r.phoneNumber()); d.setBio(r.bio());
        d.setGitHubURL(r.githubUrl()); d.setLinkedInURL(r.linkedInUrl()); d.setYearsOfExperience(r.yearsOfExperience());
        d.setSkills(resolveSkills(r.skillIds()));
    }
    private List<Skill> resolveSkills(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        List<Skill> found = skills.findByIdIn(ids);
        if (found.size() != ids.stream().distinct().count()) throw new ResourceNotFoundException("One or more skill IDs were not found");
        return found;
    }
    private void ensureNoDuplicate(String email, String phone, Long exceptId) {
        boolean conflict = developers.findByEmail(email).filter(d -> !d.getDeveloperId().equals(exceptId)).isPresent()
                || developers.findByPhoneNumber(phone).filter(d -> !d.getDeveloperId().equals(exceptId)).isPresent();
        if (conflict) throw new DuplicateResourceException("Email or phone number is already registered");
    }
    private String requiredText(String value, String key) {
        if (value == null || value.isBlank()) throw new InvalidPatchException(key + " must be a nonblank string");
        return value;
    }
    private boolean blank(String value) { return value == null || value.isBlank(); }
}
