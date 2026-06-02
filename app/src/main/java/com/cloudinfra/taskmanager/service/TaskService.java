package com.cloudinfra.taskmanager.service;

import com.cloudinfra.taskmanager.exception.ResourceNotFoundException;
import com.cloudinfra.taskmanager.model.Task;
import com.cloudinfra.taskmanager.repository.TaskRepository;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private static final Set<String> ENVIRONMENTS = Set.of("dev", "staging", "production");
    private static final Set<String> STATUSES = Set.of("pending", "in_progress", "deployed", "failed", "rollback_required");
    private static final Set<String> PRIORITIES = Set.of("low", "medium", "high", "critical");

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
    }

    @Transactional
    public Task createTask(Task task) {
        normalizeAndValidate(task);
        task.setId(null);
        return taskRepository.save(task);
    }

    @Transactional
    public Task updateTask(Long id, Task incoming) {
        normalizeAndValidate(incoming);
        Task existing = getTaskById(id);
        existing.setTitle(incoming.getTitle());
        existing.setDescription(incoming.getDescription());
        existing.setEnvironment(incoming.getEnvironment());
        existing.setStatus(incoming.getStatus());
        existing.setPriority(incoming.getPriority());
        existing.setOwner(incoming.getOwner());
        return taskRepository.save(existing);
    }

    @Transactional
    public void deleteTask(Long id) {
        Task existing = getTaskById(id);
        taskRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<Task> getTasksByStatus(String status) {
        String normalized = normalize(status);
        requireAllowed("status", normalized, STATUSES);
        return taskRepository.findByStatus(normalized);
    }

    @Transactional(readOnly = true)
    public List<Task> getTasksByEnvironment(String environment) {
        String normalized = normalize(environment);
        requireAllowed("environment", normalized, ENVIRONMENTS);
        return taskRepository.findByEnvironment(normalized);
    }

    @Transactional(readOnly = true)
    public List<Task> getTasksByPriority(String priority) {
        String normalized = normalize(priority);
        requireAllowed("priority", normalized, PRIORITIES);
        return taskRepository.findByPriority(normalized);
    }

    private void normalizeAndValidate(Task task) {
        task.setEnvironment(normalize(task.getEnvironment()));
        task.setStatus(normalize(task.getStatus()));
        task.setPriority(normalize(task.getPriority()));
        requireAllowed("environment", task.getEnvironment(), ENVIRONMENTS);
        requireAllowed("status", task.getStatus(), STATUSES);
        requireAllowed("priority", task.getPriority(), PRIORITIES);
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase();
    }

    private void requireAllowed(String field, String value, Set<String> allowedValues) {
        if (!allowedValues.contains(value)) {
            throw new IllegalArgumentException("Invalid " + field + ": " + value + ". Allowed values: " + allowedValues);
        }
    }
}
