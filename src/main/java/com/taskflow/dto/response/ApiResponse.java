package com.taskflow.dto.response;

import com.taskflow.entity.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ApiResponse {

    // ── Auth ──────────────────────────────────────────────
    @Data @Builder
    public static class AuthToken {
        private String token;
        private String type;
        private Long userId;
        private String username;
        private String email;
        private String role;
    }

    // ── User ──────────────────────────────────────────────
    @Data @Builder
    public static class UserSummary {
        private Long id;
        private String username;
        private String email;
        private String role;

        public static UserSummary from(User u) {
            return UserSummary.builder()
                    .id(u.getId())
                    .username(u.getUsername())
                    .email(u.getEmail())
                    .role(u.getRole().name())
                    .build();
        }
    }

    // ── Project ───────────────────────────────────────────
    @Data @Builder
    public static class ProjectDetail {
        private Long id;
        private String name;
        private String description;
        private UserSummary owner;
        private int taskCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static ProjectDetail from(Project p) {
            return ProjectDetail.builder()
                    .id(p.getId())
                    .name(p.getName())
                    .description(p.getDescription())
                    .owner(UserSummary.from(p.getOwner()))
                    .taskCount(p.getTasks() != null ? p.getTasks().size() : 0)
                    .createdAt(p.getCreatedAt())
                    .updatedAt(p.getUpdatedAt())
                    .build();
        }
    }

    // ── Task ──────────────────────────────────────────────
    @Data @Builder
    public static class TaskDetail {
        private Long id;
        private String title;
        private String description;
        private String status;
        private String priority;
        private LocalDate dueDate;
        private Long projectId;
        private String projectName;
        private UserSummary assignee;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static TaskDetail from(Task t) {
            return TaskDetail.builder()
                    .id(t.getId())
                    .title(t.getTitle())
                    .description(t.getDescription())
                    .status(t.getStatus().name())
                    .priority(t.getPriority().name())
                    .dueDate(t.getDueDate())
                    .projectId(t.getProject().getId())
                    .projectName(t.getProject().getName())
                    .assignee(t.getAssignee() != null ? UserSummary.from(t.getAssignee()) : null)
                    .createdAt(t.getCreatedAt())
                    .updatedAt(t.getUpdatedAt())
                    .build();
        }
    }

    // ── Comment ───────────────────────────────────────────
    @Data @Builder
    public static class CommentDetail {
        private Long id;
        private String content;
        private UserSummary author;
        private Long taskId;
        private LocalDateTime createdAt;

        public static CommentDetail from(Comment c) {
            return CommentDetail.builder()
                    .id(c.getId())
                    .content(c.getContent())
                    .author(UserSummary.from(c.getAuthor()))
                    .taskId(c.getTask().getId())
                    .createdAt(c.getCreatedAt())
                    .build();
        }
    }

    // ── Generic success/error wrapper ─────────────────────
    @Data @Builder
    public static class Success<T> {
        private String message;
        private T data;

        public static <T> Success<T> of(String message, T data) {
            return Success.<T>builder().message(message).data(data).build();
        }

        public static <T> Success<T> of(T data) {
            return Success.<T>builder().data(data).build();
        }
    }
}
