package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Project> findBySkill(@Param("skill") String skill);


    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :id OR m.developer.developerId = :id")
    List<Project> findByDeveloper(@Param("id") Long id);


    boolean existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(String title, Long ownerId);

    boolean existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
            String title, Long ownerId, Long projectId);
}