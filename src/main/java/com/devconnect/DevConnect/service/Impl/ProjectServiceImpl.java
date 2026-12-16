package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projects;
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public ProjectServiceImpl(ProjectRepository projects, DeveloperRepository developers,
                              SkillRepository skills) {
        this.projects = projects;
        this.developers = developers;
        this.skills = skills;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return toResponses(projects.findAll());
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(find(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return toResponses(projects.findBySkill(skill));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        findDeveloper(id); // 404 if the developer doesn't exist
        return toResponses(projects.findByDeveloper(id));
    }

    @Override
    public ProjectResponseDTO createProject(ProjectRequestDTO r) {
        if (projects.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(r.title(), r.ownerId())) {
            throw conflict();
        }
        Project p = new Project();
        apply(p, r);
        return ProjectResponseDTO.from(projects.save(p));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, ProjectRequestDTO r) {
        Project p = find(id);
        checkDuplicate(r.title(), r.ownerId(), id);
        apply(p, r);
        return ProjectResponseDTO.from(projects.save(p));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO r) {
        Project p = find(id);
        String title = r.title() != null ? r.title() : p.getProjectTitle();
        Long ownerId = r.ownerId() != null ? r.ownerId() : p.getOwner().getDeveloperId();
        checkDuplicate(title, ownerId, id);

        p.setProjectTitle(title);
        if (r.description() != null) p.setDescription(r.description());
        if (r.ownerId() != null) p.setOwner(findDeveloper(ownerId));
        if (r.githubUrl() != null) p.setGithubUrl(r.githubUrl());
        if (r.skillIds() != null) p.setTechStack(findSkills(r.skillIds()));

        return ProjectResponseDTO.from(projects.save(p));
    }

    private void apply(Project p, ProjectRequestDTO r) {
        p.setProjectTitle(r.title());
        p.setDescription(r.description());
        p.setOwner(findDeveloper(r.ownerId()));
        p.setGithubUrl(r.githubUrl());
        p.setTechStack(findSkills(r.skillIds()));
    }

    private Project find(Long id) {
        return projects.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloper(Long id) {
        return developers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private List<Skill> findSkills(List<Long> ids) {
        if (ids == null) return new ArrayList<>();
        var unique = new HashSet<>(ids);
        List<Skill> found = skills.findAllById(unique);
        if (found.size() != unique.size()) {
            throw new ResourceNotFoundException("Skill", "ids", ids);
        }
        return new ArrayList<>(found);
    }

    private void checkDuplicate(String title, Long ownerId, Long projectId) {
        if (projects.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, ownerId, projectId)) {
            throw conflict();
        }
    }

    private List<ProjectResponseDTO> toResponses(List<Project> list) {
        return list.stream().map(ProjectResponseDTO::from).toList();
    }

    private ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "This owner already has that title");
    }
}