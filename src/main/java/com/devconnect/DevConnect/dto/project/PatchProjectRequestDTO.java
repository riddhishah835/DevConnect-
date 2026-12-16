package com.devconnect.DevConnect.dto.project;

import java.util.List;

public record PatchProjectRequestDTO(String title, String description, Long ownerId,
                                     String githubUrl, List<Long> skillIds) {
}