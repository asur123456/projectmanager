package com.projectmanager.controller;

import com.projectmanager.dto.*;
import com.projectmanager.model.Task;
import com.projectmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired private TaskService taskService;

    // POST /api/tasks  (ADMIN only)
    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody TaskRequest req,
                                           @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(taskService.createTask(req, user.getUsername()));
    }

    // GET /api/tasks/project/{projectId}
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Task>> getTasksByProject(@PathVariable Long projectId,
                                                        @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(taskService.getTasksByProject(projectId, user.getUsername()));
    }

    // PATCH /api/tasks/{id}/status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Task> updateStatus(@PathVariable Long id,
                                             @RequestBody TaskStatusRequest req,
                                             @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(taskService.updateStatus(id, req, user.getUsername()));
    }

    // PUT /api/tasks/{id}/assign/{userId}  (ADMIN only)
    @PutMapping("/{id}/assign/{userId}")
    public ResponseEntity<Task> assignTask(@PathVariable Long id,
                                           @PathVariable Long userId,
                                           @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(taskService.assignTask(id, userId, user.getUsername()));
    }

    // DELETE /api/tasks/{id}  (ADMIN only)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id,
                                           @AuthenticationPrincipal UserDetails user) {
        taskService.deleteTask(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }
}
