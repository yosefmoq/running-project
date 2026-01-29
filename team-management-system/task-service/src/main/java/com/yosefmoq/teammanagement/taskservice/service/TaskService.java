package com.yosefmoq.teammanagement.taskservice.service;

import com.yosefmoq.teammanagement.taskservice.dto.TaskCreateRequest;
import com.yosefmoq.teammanagement.taskservice.dto.TaskResponse;
import com.yosefmoq.teammanagement.taskservice.entity.Task;
import com.yosefmoq.teammanagement.taskservice.entity.TaskStatus;
import com.yosefmoq.teammanagement.taskservice.exception.AssignedUserNotFoundException;
import com.yosefmoq.teammanagement.taskservice.exception.TaskNotFoundException;
import com.yosefmoq.teammanagement.taskservice.exception.UserServiceUnavailableException;
import com.yosefmoq.teammanagement.taskservice.feign.UserClient;
import com.yosefmoq.teammanagement.taskservice.repository.TaskRepository;
import feign.FeignException;
import feign.RetryableException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TaskService {

  private final TaskRepository taskRepository;
  private final UserClient userClient;

  public TaskResponse createTask(TaskCreateRequest request) {
    validateAssignedUser(request.getAssignedUserId());

    Task task = Task.builder()
        .title(request.getTitle())
        .description(request.getDescription())
        .status(request.getStatus() == null ? TaskStatus.TODO : request.getStatus())
        .deadline(request.getDeadline())
        .assignedUserId(request.getAssignedUserId())
        .build();

    Task saved = taskRepository.save(task);
    return toResponse(saved);
  }

  public TaskResponse getTask(Long id) {
    Task task = taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    return toResponse(task);
  }

  public TaskResponse updateTask(Long id, TaskCreateRequest request) {
    Task task = taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    validateAssignedUser(request.getAssignedUserId());

    task.setTitle(request.getTitle());
    task.setDescription(request.getDescription());
    task.setStatus(request.getStatus() == null ? TaskStatus.TODO : request.getStatus());
    task.setDeadline(request.getDeadline());
    task.setAssignedUserId(request.getAssignedUserId());

    Task saved = taskRepository.save(task);
    return toResponse(saved);
  }

  public void deleteTask(Long id) {
    if (!taskRepository.existsById(id)) {
      throw new TaskNotFoundException(id);
    }
    taskRepository.deleteById(id);
  }

  public List<TaskResponse> listTasks() {
    return taskRepository.findAll().stream().map(this::toResponse).toList();
  }

  private void validateAssignedUser(Long userId) {
    try {
      userClient.getUserById(userId);
    } catch (FeignException.NotFound ex) {
      throw new AssignedUserNotFoundException(userId);
    } catch (RetryableException ex) {
      throw new UserServiceUnavailableException("User service timeout");
    } catch (FeignException ex) {
      throw new UserServiceUnavailableException("User service unavailable");
    }
  }

  private TaskResponse toResponse(Task task) {
    return TaskResponse.builder()
        .id(task.getId())
        .title(task.getTitle())
        .description(task.getDescription())
        .status(task.getStatus())
        .deadline(task.getDeadline())
        .assignedUserId(task.getAssignedUserId())
        .build();
  }
}
