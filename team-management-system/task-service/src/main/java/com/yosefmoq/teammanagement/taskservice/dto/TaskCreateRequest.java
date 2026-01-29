package com.yosefmoq.teammanagement.taskservice.dto;

import com.yosefmoq.teammanagement.taskservice.entity.TaskStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Data
public class TaskCreateRequest {
  @NotBlank(message = "Title is required")
  private String title;

  private String description;

  private TaskStatus status;

  @FutureOrPresent(message = "Deadline must be today or in the future")
  private LocalDate deadline;

  @NotNull(message = "assignedUserId is required")
  private Long assignedUserId;
}
