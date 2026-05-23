package com.taskflow.service.impl;

import com.taskflow.dto.request.ProjectRequest;
import com.taskflow.dto.response.ApiResponse;
import com.taskflow.entity.Project;
import com.taskflow.entity.User;
import com.taskflow.exception.AccessDeniedException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ApiResponse.ProjectDetail create(ProjectRequest req, String email) {
        User owner = getUser(email);
        Project project = Project.builder()
                .name(req.getName())
                .description(req.getDescription())
                .owner(owner)
                .build();
        return ApiResponse.ProjectDetail.from(projectRepository.save(project));
    }

    public List<ApiResponse.ProjectDetail> getMyProjects(String email) {
        User owner = getUser(email);
        return projectRepository.findByOwnerId(owner.getId())
                .stream().map(ApiResponse.ProjectDetail::from).collect(Collectors.toList());
    }

    public ApiResponse.ProjectDetail getById(Long id) {
        return ApiResponse.ProjectDetail.from(findProject(id));
    }

    public ApiResponse.ProjectDetail update(Long id, ProjectRequest req, String email) {
        Project project = findProject(id);
        checkOwner(project, email);
        project.setName(req.getName());
        project.setDescription(req.getDescription());
        return ApiResponse.ProjectDetail.from(projectRepository.save(project));
    }

    public void delete(Long id, String email) {
        Project project = findProject(id);
        checkOwner(project, email);
        projectRepository.delete(project);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void checkOwner(Project project, String email) {
        if (!project.getOwner().getEmail().equals(email)) {
            throw new AccessDeniedException("You don't have permission to modify this project");
        }
    }
}
