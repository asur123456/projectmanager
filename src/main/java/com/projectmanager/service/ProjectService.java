package com.projectmanager.service;

import com.projectmanager.dto.ProjectRequest;
import com.projectmanager.exception.ApiException.*;
import com.projectmanager.model.*;
import com.projectmanager.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectService {

    @Autowired private ProjectRepository projectRepository;
    @Autowired private UserRepository userRepository;

    // Create project — only ADMIN
    public Project createProject(ProjectRequest req, String ownerEmail) {
        User owner = getUser(ownerEmail);
        if (owner.getRole() != User.Role.ADMIN)
            throw new ForbiddenException("Only ADMIN can create projects");

        Project project = new Project();
        project.setName(req.getName());
        project.setDescription(req.getDescription());
        project.setOwner(owner);
        project.setMembers(new ArrayList<>(List.of(owner))); // owner is also a member
        return projectRepository.save(project);
    }

    // Get all projects (ADMIN sees all, MEMBER sees theirs)
    public List<Project> getAllProjects(String email) {
        User user = getUser(email);
        if (user.getRole() == User.Role.ADMIN)
            return projectRepository.findAll();
        // Members see projects they belong to
        List<Project> projects = new ArrayList<>(projectRepository.findByMembersContaining(user));
        projectRepository.findByOwner(user).forEach(p -> { if (!projects.contains(p)) projects.add(p); });
        return projects;
    }

    // Get single project
    public Project getProject(Long id, String email) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Project not found: " + id));
        User user = getUser(email);
        if (user.getRole() != User.Role.ADMIN && !project.getMembers().contains(user))
            throw new ForbiddenException("You are not a member of this project");
        return project;
    }

    // Add member to project — only ADMIN
    public Project addMember(Long projectId, Long userId, String requesterEmail) {
        User requester = getUser(requesterEmail);
        if (requester.getRole() != User.Role.ADMIN)
            throw new ForbiddenException("Only ADMIN can add members");

        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new NotFoundException("Project not found"));
        User newMember = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        if (!project.getMembers().contains(newMember))
            project.getMembers().add(newMember);
        return projectRepository.save(project);
    }

    // Remove member — only ADMIN
    public Project removeMember(Long projectId, Long userId, String requesterEmail) {
        User requester = getUser(requesterEmail);
        if (requester.getRole() != User.Role.ADMIN)
            throw new ForbiddenException("Only ADMIN can remove members");

        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new NotFoundException("Project not found"));
        User member = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));

        project.getMembers().remove(member);
        return projectRepository.save(project);
    }

    // Delete project — only ADMIN
    public void deleteProject(Long id, String requesterEmail) {
        User requester = getUser(requesterEmail);
        if (requester.getRole() != User.Role.ADMIN)
            throw new ForbiddenException("Only ADMIN can delete projects");
        projectRepository.deleteById(id);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new NotFoundException("User not found: " + email));
    }
}
