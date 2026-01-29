package com.yosefmoq.teammanagement.taskservice.repository;

import com.yosefmoq.teammanagement.taskservice.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
