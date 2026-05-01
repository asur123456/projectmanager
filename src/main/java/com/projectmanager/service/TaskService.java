package com.projectmanager.service;

import com.projectmanager.dto.*;
import com.projectmanager.exception.ApiException.*;
import com.projectmanager.model.*;
import com.projectmanager.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
public class TaskService {

    @Autowired private TaskRepository taskRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private UserRepository userRepository;

    // Create task — only ADMIN
    public Task createTask(TaskRequest req, String requesterEmail) {
        User requester = getUser(requesterEmail);
        if (requester.getRole() != User.Role.ADMIN)
            throw new ForbiddenException("Only ADMIN can create tasks");

        Project project = projectRepository.findById(req.getProjectId())
            .orElseThrow(() -> new NotFoundException("Project not found: " + req.getProjectId()));

        Task task = new Task();
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        task.setPriority(req.getPriority());
        task.setDueDate(req.getDueDate());
        task.setProject(project);

        if (req.getAssigneeId() != null) {
            User assignee = userRepository.findById(req.getAssigneeId())
                .orElseThrow(() -> new NotFoundException("Assignee not found: " + req.getAssigneeId()));
            if (!project.getMembers().contains(assignee))
                throw new BadRequestException("Assignee is not a member of this project");
            task.setAssignee(assignee);
        }

        return taskRepository.save(task);
    }

    // Get tasks for a project
    public List<Task> getTasksByProject(Long projectId, String email) {
        User user = getUser(email);
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new NotFoundException("Project not found"));

        if (user.getRole() != User.Role.ADMIN && !project.getMembers().contains(user))
            throw new ForbiddenException("Not a member of this project");

        return taskRepository.findByProject(project);
    }

    // Update task status — ADMIN or the assigned member
    public Task updateStatus(Long taskId, TaskStatusRequest req, String email) {
        User user = getUser(email);
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new NotFoundException("Task not found: " + taskId));

        boolean isAdmin = user.getRole() == User.Role.ADMIN;
        boolean isAssignee = task.getAssignee() != null && task.getAssignee().equals(user);

        if (!isAdmin && !isAssignee)
            throw new ForbiddenException("Only ADMIN or the assigned member can update status");

        task.setStatus(req.getStatus());
        return taskRepository.save(task);
    }

    // Assign task to a user — only ADMIN
    public Task assignTask(Long taskId, Long userId, String requesterEmail) {
        User requester = getUser(requesterEmail);
        if (requester.getRole() != User.Role.ADMIN)
            throw new ForbiddenException("Only ADMIN can assign tasks");

        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new NotFoundException("Task not found"));
        User assignee = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));

        if (!task.getProject().getMembers().contains(assignee))
            throw new BadRequestException("User is not a member of this project");

        task.setAssignee(assignee);
        return taskRepository.save(task);
    }

    // Delete task — only ADMIN
    public void deleteTask(Long taskId, String requesterEmail) {
        User requester = getUser(requesterEmail);
        if (requester.getRole() != User.Role.ADMIN)
            throw new ForbiddenException("Only ADMIN can delete tasks");
        taskRepository.deleteById(taskId);
    }

    // Dashboard summary for logged-in user
    public Map<String, Object> getDashboard(String email) {
        User user = getUser(email);
        Map<String, Object> dashboard = new LinkedHashMap<>();

        if (user.getRole() == User.Role.ADMIN) {
            dashboard.put("totalTasks",    taskRepository.count());
            dashboard.put("totalProjects", projectRepository.count());
            dashboard.put("totalUsers",    userRepository.count());
            dashboard.put("todoTasks",     taskRepository.findAll().stream()
                .filter(t -> t.getStatus() == Task.Status.TODO).count());
            dashboard.put("inProgressTasks", taskRepository.findAll().stream()
                .filter(t -> t.getStatus() == Task.Status.IN_PROGRESS).count());
            dashboard.put("doneTasks",     taskRepository.findAll().stream()
                .filter(t -> t.getStatus() == Task.Status.DONE).count());
            dashboard.put("overdueTasks",  taskRepository.findAll().stream()
                .filter(Task::isOverdue).count());
        } else {
            List<Task> myTasks = taskRepository.findByAssignee(user);
            List<Task> overdue = taskRepository.findOverdueTasksForUser(user, LocalDate.now());
            dashboard.put("myTasks",        myTasks.size());
            dashboard.put("todoTasks",      myTasks.stream().filter(t -> t.getStatus() == Task.Status.TODO).count());
            dashboard.put("inProgressTasks",myTasks.stream().filter(t -> t.getStatus() == Task.Status.IN_PROGRESS).count());
            dashboard.put("doneTasks",      myTasks.stream().filter(t -> t.getStatus() == Task.Status.DONE).count());
            dashboard.put("overdueTasks",   overdue.size());
            dashboard.put("overdueList",    overdue);
        }

        return dashboard;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new NotFoundException("User not found: " + email));
    }
}
