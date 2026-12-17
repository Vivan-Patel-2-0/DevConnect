package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService service;
    public DeveloperController(DeveloperService service) { this.service = service; }
    @GetMapping public List<DeveloperResponseDTO> getAll() { return service.getAllDevelopers(); }
    @GetMapping("/search") public List<DeveloperResponseDTO> search(@RequestParam String skill) { return service.getDevelopersBySkill(skill); }
    @GetMapping("/{id}") public DeveloperResponseDTO getById(@PathVariable Long id) { return service.getDeveloperById(id); }
    @PostMapping public ResponseEntity<DeveloperResponseDTO> create(@RequestBody DeveloperRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDeveloper(request));
    }
    @PutMapping("/{id}") public DeveloperResponseDTO replace(@PathVariable Long id, @RequestBody DeveloperRequestDTO request) {
        return service.replaceDeveloper(id, request);
    }
    @PatchMapping("/{id}") public DeveloperResponseDTO patch(@PathVariable Long id, @RequestBody DeveloperPatchRequestDTO patch) {
        return service.updateDeveloper(id, patch);
    }
}
