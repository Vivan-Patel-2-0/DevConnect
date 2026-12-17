package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponseDTO(Long id, String projectTitle, String description, String githubUrl,
                                 Long ownerId, List<String> techStack, LocalDateTime createdAt) {
    public static ProjectResponseDTO from(Project project) {
        return new ProjectResponseDTO(project.getProjectId(), project.getProjectTitle(), project.getDescription(),
                project.getGithubUrl(), project.getOwner().getDeveloperId(),
                project.getTechStack() == null ? List.of() : project.getTechStack().stream().map(s -> s.getName()).sorted().toList(),
                project.getCreatedAt());
    }
}
