package com.projectmanager.dto;

import com.projectmanager.model.Task;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class TaskRequest {
    @NotBlank private String title;
    private String description;
    private Task.Priority priority = Task.Priority.MEDIUM;
    private LocalDate dueDate;
    @NotNull private Long projectId;
    private Long assigneeId;
}
