package com.cloudinfra.taskmanager;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cloudinfra.taskmanager.controller.HealthController;
import com.cloudinfra.taskmanager.controller.TaskController;
import com.cloudinfra.taskmanager.model.Task;
import com.cloudinfra.taskmanager.service.TaskService;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({TaskController.class, HealthController.class})
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @MockBean
    private DataSource dataSource;

    @Test
    void healthEndpointReturnsDatabaseConnectivity() throws Exception {
        Connection connection = Mockito.mock(Connection.class);
        DatabaseMetaData metadata = Mockito.mock(DatabaseMetaData.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(2)).thenReturn(true);
        when(connection.getMetaData()).thenReturn(metadata);
        when(metadata.getDatabaseProductName()).thenReturn("PostgreSQL");

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database.connected").value(true));
    }

    @Test
    void getTasksEndpointReturnsTasks() throws Exception {
        Task task = sampleTask();
        task.setId(1L);
        when(taskService.getAllTasks()).thenReturn(List.of(task));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Create RDS"))
                .andExpect(jsonPath("$[0].environment").value("dev"));
    }

    @Test
    void postTaskEndpointCreatesTask() throws Exception {
        Task created = sampleTask();
        created.setId(2L);
        when(taskService.createTask(any(Task.class))).thenReturn(created);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Create RDS",
                                  "description": "Provision PostgreSQL database",
                                  "environment": "dev",
                                  "status": "pending",
                                  "priority": "high",
                                  "owner": "platform"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void invalidTaskReturnsCleanError() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "description": "Provision PostgreSQL database",
                                  "environment": "qa",
                                  "status": "pending",
                                  "priority": "high",
                                  "owner": "platform"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("title")));
    }

    private Task sampleTask() {
        return new Task("Create RDS", "Provision PostgreSQL database", "dev", "pending", "high", "platform");
    }
}
