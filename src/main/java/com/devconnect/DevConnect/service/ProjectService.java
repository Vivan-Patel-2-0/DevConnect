package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import java.util.List;

public interface ProjectService {
    List<ProjectResponseDTO> getAllProjects();
    ProjectResponseDTO getProjectById(Long id);
    List<ProjectResponseDTO> getProjectsBySkill(String skill);
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long id);
    ProjectResponseDTO createProject(ProjectRequestDTO request);
    ProjectResponseDTO replaceProject(Long id, ProjectRequestDTO request);
    ProjectResponseDTO updateProject(Long id, ProjectPatchRequestDTO patch);
}
