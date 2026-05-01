package com.projectmanager.dto;

import com.projectmanager.model.Task;
import lombok.Data;

@Data
public class TaskStatusRequest {
    private Task.Status status;
}
