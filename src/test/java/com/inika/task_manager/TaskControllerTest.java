package com.inika.task_manager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import java.time.LocalDate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void createTask_returns201AndJson_whenValidBody() throws Exception {
        // Arrange
        Task created = new Task("Buy milk", "From store", LocalDate.now().plusDays(2), Priority.HIGH);
        created.setId(1L);
        when(taskService.createTask(any(TaskRequestDTO.class))).thenReturn(created);

        // Act & Assert
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Buy milk",
                                  "description": "From store",
                                  "dueDate": "%s",
                                  "priority": "HIGH"
                                }
                                """.formatted(LocalDate.now().plusDays(2))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Buy milk"))
                .andExpect(jsonPath("$.completed").value(false));
    }
    @Test
    void createTask_returns400_whenTitleBlank() throws Exception {
    // Act & Assert
    mockMvc.perform(post("/api/tasks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {
                              "title": "",
                              "description": "No title",
                              "dueDate": "%s",
                              "priority": "HIGH"
                            }
                            """.formatted(LocalDate.now().plusDays(2))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Validation Failed"))
            .andExpect(jsonPath("$.details.title").exists());
        }
        @Test
        void createTask_returns400_whenDueDateInPast() throws Exception {
    // Act & Assert
    mockMvc.perform(post("/api/tasks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {
                              "title": "Valid title",
                              "description": "Past due date",
                              "dueDate": "%s",
                              "priority": "LOW"
                            }
                            """.formatted(LocalDate.now().minusDays(1))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Validation Failed"))
            .andExpect(jsonPath("$.details.dueDate").exists());
            }
        @Test
        void getTaskById_returns200_whenServiceReturnsTask() throws Exception {
    // Arrange
    Task found = new Task("Buy milk", "From store", LocalDate.now().plusDays(2), Priority.HIGH);
    found.setId(1L);
    when(taskService.getTaskById(1L)).thenReturn(found);

    // Act & Assert
    mockMvc.perform(get("/api/tasks/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title").value("Buy milk"));
}
@Test
void getTaskById_returns404_whenServiceThrows() throws Exception {
    // Arrange
    when(taskService.getTaskById(999L))
            .thenThrow(new TaskNotFoundException(999L));

    // Act & Assert
    mockMvc.perform(get("/api/tasks/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.error").value("Not Found"))
            .andExpect(jsonPath("$.message").value("Task not found with id: 999"));
}
@Test
void markComplete_returns200_whenTaskExists() throws Exception {
    // Arrange
    Task completed = new Task("Buy milk", "From store", LocalDate.now().plusDays(2), Priority.HIGH);
    completed.setId(1L);
    completed.setCompleted(true);
    when(taskService.markComplete(1L)).thenReturn(completed);

    // Act & Assert
    mockMvc.perform(patch("/api/tasks/1/complete"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.completed").value(true));
}
@Test
void deleteTask_returns204_whenServiceSucceeds() throws Exception {
    // Act & Assert
    mockMvc.perform(delete("/api/tasks/1"))
            .andExpect(status().isNoContent());
}
@Test
void deleteTask_returns404_whenServiceThrows() throws Exception {
    // Arrange
    doThrow(new TaskNotFoundException(999L))
            .when(taskService).deleteTask(999L);

    // Act & Assert
    mockMvc.perform(delete("/api/tasks/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.error").value("Not Found"));
}

}