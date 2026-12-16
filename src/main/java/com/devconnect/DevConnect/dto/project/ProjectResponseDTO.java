package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponseDTO(Long id, String title, String description, Long ownerId,
                                 String ownerName, String githubUrl, List<String> skills,
                                 LocalDateTime createdAt) {

    public static ProjectResponseDTO from(Project p) {
        List<String> skills = p.getTechStack() == null ? List.of()
                : p.getTechStack().stream().map(Skill::getName).sorted().toList();

        return new ProjectResponseDTO(p.getProjectId(), p.getProjectTitle(), p.getDescription(),
                p.getOwner().getDeveloperId(), p.getOwner().getName(), p.getGithubUrl(),
                skills, p.getCreatedAt());
    }
}