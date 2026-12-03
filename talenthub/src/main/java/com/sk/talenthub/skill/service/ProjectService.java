package com.sk.talenthub.skill.service;

import java.util.List;

import com.sk.talenthub.skill.dto.ProjectRequest;
import com.sk.talenthub.skill.entity.Project;
import com.sk.talenthub.user.entity.User;

public interface ProjectService {

    Project createProject(
            User user,
            ProjectRequest request
    );

    Project updateProject(
            User user,
            Long projectId,
            ProjectRequest request
    );

    Project getProjectById(Long projectId);

    List<Project> getMyProjects(User user);

    void deleteProject(
            User user,
            Long projectId
    );
}