package com.cloudinfra.taskmanager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cloudinfra.taskmanager.exception.ResourceNotFoundException;
import com.cloudinfra.taskmanager.model.Task;
import com.cloudinfra.taskmanager.repository.TaskRepository;
import com.cloudinfra.taskmanager.service.TaskService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository);
    }

    @Test
    void createTaskNormalizesAndSavesTask() {
        Task task = sampleTask();
        task.setEnvironment("DEV");
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task saved = taskService.createTask(task);

        assertThat(saved.getEnvironment()).isEqualTo("dev");
        verify(taskRepository).save(task);
    }

    @Test
    void getTaskReturnsExistingTask() {
        Task task = sampleTask();
        task.setId(10L);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

        assertThat(taskService.getTaskById(10L)).isEqualTo(task);
    }

    @Test
    void updateTaskCopiesIncomingFields() {
        Task existing = sampleTask();
        existing.setId(1L);
        Task incoming = new Task("Deploy API", "Deploy latest image", "production", "deployed", "critical", "release");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task updated = taskService.updateTask(1L, incoming);

        assertThat(updated.getTitle()).isEqualTo("Deploy API");
        assertThat(updated.getPriority()).isEqualTo("critical");
    }

    @Test
    void deleteTaskRemovesExistingTask() {
        Task task = sampleTask();
        task.setId(4L);
        when(taskRepository.findById(4L)).thenReturn(Optional.of(task));

        taskService.deleteTask(4L);

        verify(taskRepository).delete(task);
    }

    @Test
    void filterByStatusValidatesStatus() {
        when(taskRepository.findByStatus("pending")).thenReturn(List.of(sampleTask()));

        List<Task> tasks = taskService.getTasksByStatus("PENDING");

        assertThat(tasks).hasSize(1);
        verify(taskRepository).findByStatus("pending");
    }

    @Test
    void missingTaskThrowsNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    private Task sampleTask() {
        return new Task("Build AMI", "Bake image for EC2 deployment", "dev", "pending", "high", "platform");
    }
}
