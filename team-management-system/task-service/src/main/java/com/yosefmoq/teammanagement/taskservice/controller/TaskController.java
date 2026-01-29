package com.yosefmoq.teammanagement.taskservice.controller;

import com.yosefmoq.teammanagement.taskservice.dto.TaskCreateRequest;
import com.yosefmoq.teammanagement.taskservice.dto.TaskResponse;
import com.yosefmoq.teammanagement.taskservice.service.TaskService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

  private final TaskService taskService;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TaskResponse createTask(@Valid @RequestBody TaskCreateRequest request) {
    return taskService.createTask(request);
  }

  @GetMapping("/{id}")
  public TaskResponse getTask(@PathVariable Long id) {
    return taskService.getTask(id);
  }

  @PutMapping("/{id}")
  public TaskResponse updateTask(@PathVariable Long id, @Valid @RequestBody TaskCreateRequest request) {
    return taskService.updateTask(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteTask(@PathVariable Long id) {
    taskService.deleteTask(id);
  }

  @GetMapping
  public List<TaskResponse> listTasks() {
    return taskService.listTasks();
  }
}
