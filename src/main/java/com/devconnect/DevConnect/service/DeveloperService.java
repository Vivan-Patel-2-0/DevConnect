package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.DeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import java.util.List;

public interface DeveloperService {
    List<DeveloperResponseDTO> getAllDevelopers();
    DeveloperResponseDTO getDeveloperById(Long id);
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);
    DeveloperResponseDTO createDeveloper(DeveloperRequestDTO request);
    DeveloperResponseDTO replaceDeveloper(Long id, DeveloperRequestDTO request);
    DeveloperResponseDTO updateDeveloper(Long id, DeveloperPatchRequestDTO patch);
}
