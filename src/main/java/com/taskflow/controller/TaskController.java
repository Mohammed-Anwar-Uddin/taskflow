package com.taskflow.controller;

import com.taskflow.dto.request.TaskRequest;
import com.taskflow.dto.response.ApiResponse;
import com.taskflow.entity.Task;
import com.taskflow.service.impl.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<ApiResponse.TaskDetail> create(
            @Valid @RequestBody TaskRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.create(req, userDetails.getUsername()));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<ApiResponse.TaskDetail>> getByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(taskService.getByProject(projectId));
    }

    @GetMapping("/project/{projectId}/status/{status}")
    public ResponseEntity<List<ApiResponse.TaskDetail>> getByStatus(
            @PathVariable Long projectId,
            @PathVariable Task.Status status) {
        return ResponseEntity.ok(taskService.getByProjectAndStatus(projectId, status));
    }

    @GetMapping("/my-tasks")
    public ResponseEntity<List<ApiResponse.TaskDetail>> getMyTasks(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(taskService.getMyTasks(userDetails.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse.TaskDetail> getById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse.TaskDetail> update(
            @PathVariable Long id,
            @RequestBody TaskRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(taskService.update(id, req, userDetails.getUsername()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse.TaskDetail> updateStatus(
            @PathVariable Long id,
            @RequestParam Task.Status status,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(taskService.updateStatus(id, status, userDetails.getUsername()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse.Success<String>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        taskService.delete(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.Success.of("Task deleted successfully", null));
    }
}
