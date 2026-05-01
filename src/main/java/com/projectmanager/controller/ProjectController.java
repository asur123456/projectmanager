package com.projectmanager.controller;

import com.projectmanager.dto.ProjectRequest;
import com.projectmanager.model.Project;
import com.projectmanager.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired private ProjectService projectService;

    // GET /api/projects
    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(projectService.getAllProjects(user.getUsername()));
    }

    // GET /api/projects/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Project> getProject(@PathVariable Long id,
                                              @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(projectService.getProject(id, user.getUsername()));
    }

    // POST /api/projects  (ADMIN only)
    @PostMapping
    public ResponseEntity<Project> createProject(@Valid @RequestBody ProjectRequest req,
                                                 @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(projectService.createProject(req, user.getUsername()));
    }

    // POST /api/projects/{id}/members/{userId}  (ADMIN only)
    @PostMapping("/{id}/members/{userId}")
    public ResponseEntity<Project> addMember(@PathVariable Long id,
                                             @PathVariable Long userId,
                                             @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(projectService.addMember(id, userId, user.getUsername()));
    }

    // DELETE /api/projects/{id}/members/{userId}  (ADMIN only)
    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Project> removeMember(@PathVariable Long id,
                                                @PathVariable Long userId,
                                                @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(projectService.removeMember(id, userId, user.getUsername()));
    }

    // DELETE /api/projects/{id}  (ADMIN only)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id,
                                              @AuthenticationPrincipal UserDetails user) {
        projectService.deleteProject(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }
}
