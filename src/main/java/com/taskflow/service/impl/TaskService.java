package com.taskflow.service.impl;

import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.response.ApiResponse;
import com.taskflow.entity.*;
import com.taskflow.exception.AccessDeniedException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ApiResponse.TaskDetail create(TaskRequest req, String email) {
        Project project = findProject(req.getProjectId());
        checkProjectAccess(project, email);

        User assignee = null;
        if (req.getAssigneeId() != null) {
            assignee = userRepository.findById(req.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
        }

        Task task = Task.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .status(req.getStatus() != null ? req.getStatus() : Task.Status.TODO)
                .priority(req.getPriority() != null ? req.getPriority() : Task.Priority.MEDIUM)
                .dueDate(req.getDueDate())
                .project(project)
                .assignee(assignee)
                .build();

        return ApiResponse.TaskDetail.from(taskRepository.save(task));
    }

    public List<ApiResponse.TaskDetail> getByProject(Long projectId) {
        findProject(projectId);
        return taskRepository.findByProjectId(projectId)
                .stream().map(ApiResponse.TaskDetail::from).collect(Collectors.toList());
    }

    public List<ApiResponse.TaskDetail> getByProjectAndStatus(Long projectId, Task.Status status) {
        findProject(projectId);
        return taskRepository.findByProjectIdAndStatus(projectId, status)
                .stream().map(ApiResponse.TaskDetail::from).collect(Collectors.toList());
    }

    public List<ApiResponse.TaskDetail> getMyTasks(String email) {
        User user = getUser(email);
        return taskRepository.findByAssigneeId(user.getId())
                .stream().map(ApiResponse.TaskDetail::from).collect(Collectors.toList());
    }

    public ApiResponse.TaskDetail getById(Long id) {
        return ApiResponse.TaskDetail.from(findTask(id));
    }

    public ApiResponse.TaskDetail update(Long id, TaskRequest req, String email) {
        Task task = findTask(id);
        checkProjectAccess(task.getProject(), email);

        if (req.getTitle() != null) task.setTitle(req.getTitle());
        if (req.getDescription() != null) task.setDescription(req.getDescription());
        if (req.getStatus() != null) task.setStatus(req.getStatus());
        if (req.getPriority() != null) task.setPriority(req.getPriority());
        if (req.getDueDate() != null) task.setDueDate(req.getDueDate());

        if (req.getAssigneeId() != null) {
            User assignee = userRepository.findById(req.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            task.setAssignee(assignee);
        }

        return ApiResponse.TaskDetail.from(taskRepository.save(task));
    }

    public ApiResponse.TaskDetail updateStatus(Long id, Task.Status status, String email) {
        Task task = findTask(id);
        checkProjectAccess(task.getProject(), email);
        task.setStatus(status);
        return ApiResponse.TaskDetail.from(taskRepository.save(task));
    }

    public void delete(Long id, String email) {
        Task task = findTask(id);
        checkProjectAccess(task.getProject(), email);
        taskRepository.delete(task);
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void checkProjectAccess(Project project, String email) {
        if (!project.getOwner().getEmail().equals(email)) {
            throw new AccessDeniedException("You don't have access to this project");
        }
    }
}
