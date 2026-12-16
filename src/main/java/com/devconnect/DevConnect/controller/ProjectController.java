package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectResponseDTO> getAll() {
        return projectService.getAllProjects();
    }

    @GetMapping("/{id}")
    public ProjectResponseDTO getById(@PathVariable Long id) {
        return projectService.getProjectById(id);
    }

    @GetMapping("/search")
    public List<ProjectResponseDTO> search(@RequestParam String skill) {
        return projectService.getProjectsBySkill(skill);
    }

    @GetMapping("/developers/{id}")
    public List<ProjectResponseDTO> byDeveloper(@PathVariable Long id) {
        return projectService.getProjectsByDeveloperId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponseDTO create(@RequestBody ProjectRequestDTO request) {
        return projectService.createProject(request);
    }

    @PutMapping("/{id}")
    public ProjectResponseDTO replace(@PathVariable Long id, @RequestBody ProjectRequestDTO request) {
        return projectService.replaceProject(id, request);
    }

    @PatchMapping("/{id}")
    public ProjectResponseDTO update(@PathVariable Long id, @RequestBody PatchProjectRequestDTO request) {
        return projectService.updateProject(id, request);
    }
}