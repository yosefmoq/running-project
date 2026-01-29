package com.yosefmoq.teammanagement.taskservice.dto;

import com.yosefmoq.teammanagement.taskservice.entity.TaskStatus;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TaskResponse {
  Long id;
  String title;
  String description;
  TaskStatus status;
  LocalDate deadline;
  Long assignedUserId;
}
