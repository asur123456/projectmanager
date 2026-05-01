package com.projectmanager.repository;

import com.projectmanager.model.Task;
import com.projectmanager.model.User;
import com.projectmanager.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByAssignee(User user);
    List<Task> findByProject(Project project);
    List<Task> findByProjectAndStatus(Project project, Task.Status status);
    List<Task> findByAssigneeAndStatus(User user, Task.Status status);

    // Overdue: due date passed and not done
    @Query("SELECT t FROM Task t WHERE t.assignee = :user AND t.status != 'DONE' AND t.dueDate < :today")
    List<Task> findOverdueTasksForUser(User user, LocalDate today);

    @Query("SELECT t FROM Task t WHERE t.project = :project AND t.status != 'DONE' AND t.dueDate < :today")
    List<Task> findOverdueTasksForProject(Project project, LocalDate today);
}
