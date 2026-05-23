package com.taskflow.service.impl;

import com.taskflow.dto.request.CommentRequest;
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
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public ApiResponse.CommentDetail add(Long taskId, CommentRequest req, String email) {
        Task task = findTask(taskId);
        User author = getUser(email);

        Comment comment = Comment.builder()
                .content(req.getContent())
                .task(task)
                .author(author)
                .build();

        return ApiResponse.CommentDetail.from(commentRepository.save(comment));
    }

    public List<ApiResponse.CommentDetail> getByTask(Long taskId) {
        findTask(taskId);
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId)
                .stream().map(ApiResponse.CommentDetail::from).collect(Collectors.toList());
    }

    public void delete(Long commentId, String email) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        if (!comment.getAuthor().getEmail().equals(email)) {
            throw new AccessDeniedException("You can only delete your own comments");
        }

        commentRepository.delete(comment);
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
