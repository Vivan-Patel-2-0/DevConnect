package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.service.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projects;
    private final DeveloperRepository developers;
    private final SkillRepository skills;
    public ProjectServiceImpl(ProjectRepository projects, DeveloperRepository developers, SkillRepository skills) {
        this.projects = projects; this.developers = developers; this.skills = skills;
    }
    @Override public List<ProjectResponseDTO> getAllProjects() { return projects.findAll().stream().map(ProjectResponseDTO::from).toList(); }
    @Override public ProjectResponseDTO getProjectById(Long id) { return ProjectResponseDTO.from(requireProject(id)); }
    @Override public List<ProjectResponseDTO> getProjectsBySkill(String skill) { return projects.findBySkillName(skill).stream().map(ProjectResponseDTO::from).toList(); }
    @Override public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developers.existsById(id)) throw new ResourceNotFoundException("Developer " + id + " not found");
        return projects.findByDeveloperId(id).stream().map(ProjectResponseDTO::from).toList();
    }
    @Override public ProjectResponseDTO createProject(ProjectRequestDTO request) {
        Project p = new Project(); apply(p, request); return ProjectResponseDTO.from(projects.save(p));
    }
    @Override public ProjectResponseDTO replaceProject(Long id, ProjectRequestDTO request) {
        Project p = requireProject(id); apply(p, request); return ProjectResponseDTO.from(projects.save(p));
    }
    @Override public ProjectResponseDTO updateProject(Long id, ProjectPatchRequestDTO patch) {
        Project p = requireProject(id);
        if (patch.hasProjectTitle()) p.setProjectTitle(requiredText(patch.getProjectTitle(), "projectTitle"));
        if (patch.hasDescription()) p.setDescription(requiredText(patch.getDescription(), "description"));
        if (patch.hasGithubUrl()) p.setGithubUrl(patch.getGithubUrl());
        if (patch.hasOwnerId()) {
            if (patch.getOwnerId() == null) throw new InvalidPatchException("ownerId cannot be null");
            p.setOwner(resolveOwner(patch.getOwnerId()));
        }
        if (patch.hasTechStackIds()) p.setTechStack(resolveSkills(patch.getTechStackIds()));
        return ProjectResponseDTO.from(projects.save(p));
    }
    private void apply(Project p, ProjectRequestDTO r) {
        if (r.projectTitle() == null || r.projectTitle().isBlank() || r.description() == null || r.description().isBlank() || r.ownerId() == null)
            throw new InvalidPatchException("projectTitle, description and ownerId are required and cannot be blank");
        p.setProjectTitle(r.projectTitle()); p.setDescription(r.description()); p.setGithubUrl(r.githubUrl());
        p.setOwner(resolveOwner(r.ownerId())); p.setTechStack(resolveSkills(r.techStackIds()));
    }
    private Project requireProject(Long id) { return projects.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project " + id + " not found")); }
    private Developer resolveOwner(Long id) { return developers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Developer " + id + " not found")); }
    private List<Skill> resolveSkills(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        List<Skill> found = skills.findByIdIn(ids);
        if (found.size() != ids.stream().distinct().count()) throw new ResourceNotFoundException("One or more skill IDs were not found");
        return found;
    }
    private String requiredText(String value, String key) {
        if (value == null || value.isBlank()) throw new InvalidPatchException(key + " must be a nonblank string");
        return value;
    }
}
