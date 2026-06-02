package com.cloudinfra.taskmanager.repository;

import com.cloudinfra.taskmanager.model.Task;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStatus(String status);

    List<Task> findByEnvironment(String environment);

    List<Task> findByPriority(String priority);
}
