package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from).toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long id) {
        return DeveloperResponseDTO.from(find(id));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from).toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(
                request.getEmail(), request.getPhoneNumber())) {
            throw conflict();
        }
        Developer developer = new Developer();
        apply(developer, request);
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }


    @Override
    public DeveloperResponseDTO replaceDeveloper(Long id, CreateDeveloperRequestDTO request) {
        Developer developer = find(id);
        checkDuplicates(id, request.getEmail(), request.getPhoneNumber());
        apply(developer, request);
        developer.setUpdatedAt(LocalDateTime.now());
        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }


    @Override
    public DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO r) {
        Developer d = find(id);
        checkDuplicates(id, r.getEmail(), r.getPhoneNumber());

        if (r.getName() != null) d.setName(r.getName());
        if (r.getEmail() != null) d.setEmail(r.getEmail());
        if (r.getPhoneNumber() != null) d.setPhoneNumber(r.getPhoneNumber());
        if (r.getBio() != null) d.setBio(r.getBio());
        if (r.getGithubUrl() != null) d.setGitHubURL(r.getGithubUrl());
        if (r.getLinkedInUrl() != null) d.setLinkedInURL(r.getLinkedInUrl());
        if (r.getYearsOfExperience() != null) d.setYearsOfExperience(r.getYearsOfExperience());
        if (r.getSkillIds() != null) d.setSkills(findSkills(r.getSkillIds()));

        d.setUpdatedAt(LocalDateTime.now());
        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(d));
    }

    private void apply(Developer d, CreateDeveloperRequestDTO r) {
        d.setName(r.getName());
        d.setEmail(r.getEmail());
        d.setPhoneNumber(r.getPhoneNumber());
        d.setBio(r.getBio());
        d.setGitHubURL(r.getGithubUrl());
        d.setLinkedInURL(r.getLinkedInUrl());
        d.setYearsOfExperience(r.getYearsOfExperience());
        d.setSkills(findSkills(r.getSkillIds()));
    }

    private Developer find(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private List<Skill> findSkills(List<Long> ids) {
        if (ids == null) return new ArrayList<>();
        var uniqueIds = new HashSet<>(ids);
        List<Skill> skills = skillRepository.findAllById(uniqueIds);
        if (skills.size() != uniqueIds.size()) {
            throw new ResourceNotFoundException("Skill", "ids", ids);
        }
        return new ArrayList<>(skills);
    }

    private void checkDuplicates(Long id, String email, String phone) {
        if ((email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, id))
                || (phone != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, id))) {
            throw conflict();
        }
    }

    private ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone already used");
    }
}