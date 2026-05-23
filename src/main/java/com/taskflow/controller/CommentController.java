package com.taskflow.controller;

import com.taskflow.dto.request.CommentRequest;
import com.taskflow.dto.response.ApiResponse;
import com.taskflow.service.impl.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<ApiResponse.CommentDetail> add(
            @PathVariable Long taskId,
            @Valid @RequestBody CommentRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(commentService.add(taskId, req, userDetails.getUsername()));
    }

    @GetMapping
    public ResponseEntity<List<ApiResponse.CommentDetail>> getByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(commentService.getByTask(taskId));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<ApiResponse.Success<String>> delete(
            @PathVariable Long taskId,
            @PathVariable Long commentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        commentService.delete(commentId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.Success.of("Comment deleted", null));
    }
}
