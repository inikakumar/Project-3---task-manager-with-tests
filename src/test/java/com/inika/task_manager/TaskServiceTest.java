package com.inika.task_manager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    // ------------------------------------------------------------------
    // Test 1: createTask builds a Task from the DTO
    // ------------------------------------------------------------------
    @Test
    void createTask_returnsTaskWithCorrectFields_whenValidDto() {
        // Arrange
        TaskRequestDTO dto = new TaskRequestDTO();
        dto.setTitle("Learn Spring Boot");
        dto.setDescription("Unit test");
        dto.setDueDate(LocalDate.now().plusDays(7));
        dto.setPriority(Priority.HIGH);

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Task result = taskService.createTask(dto);

        // Assert
        assertThat(result.getTitle()).isEqualTo("Learn Spring Boot");
        assertThat(result.getDescription()).isEqualTo("Unit test");
        assertThat(result.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(result.getDueDate()).isEqualTo(dto.getDueDate());
        assertThat(result.isCompleted()).isFalse();
        assertThat(result.getCreatedAt()).isNotNull();
    }

    // ------------------------------------------------------------------
    // Test 2: getTaskById returns the task when it exists
    // ------------------------------------------------------------------
    @Test
    void getTaskById_returnsTask_whenExists() {
        // Arrange
        Task task = new Task("Buy milk", "From store", LocalDate.now().plusDays(1), Priority.MEDIUM);
        task.setId(1L);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        // Act
        Task result = taskService.getTaskById(1L);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Buy milk");
        assertThat(result.getPriority()).isEqualTo(Priority.MEDIUM);
    }

    // ------------------------------------------------------------------
    // Test 3: getTaskById throws when the task is missing
    // ------------------------------------------------------------------
    @Test
    void getTaskById_throwsTaskNotFoundException_whenMissing() {
        // Arrange
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.getTaskById(999L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("999");
    }

    // ------------------------------------------------------------------
    // Test 4: getAllTasks sorts by priority, then due date
    // ------------------------------------------------------------------
    @Test
    void getAllTasks_sortsByPriorityThenDueDate() {
        // Arrange
        Task low = new Task("Low", null, LocalDate.now().plusDays(1), Priority.LOW);
        Task high = new Task("High", null, LocalDate.now().plusDays(5), Priority.HIGH);
        Task mediumEarly = new Task("Medium Early", null, LocalDate.now().plusDays(2), Priority.MEDIUM);
        Task mediumLate = new Task("Medium Late", null, LocalDate.now().plusDays(4), Priority.MEDIUM);

        when(taskRepository.findAll()).thenReturn(List.of(low, mediumLate, high, mediumEarly));

        // Act
        List<Task> result = taskService.getAllTasks(null, null);

        // Assert — HIGH, then MEDIUM (early before late), then LOW
        assertThat(result).extracting(Task::getTitle)
                .containsExactly("High", "Medium Early", "Medium Late", "Low");
    }

    // ------------------------------------------------------------------
    // Test 5: markComplete sets completed = true
    // ------------------------------------------------------------------
    @Test
    void markComplete_setsCompletedToTrue() {
        // Arrange
        Task task = new Task("Do it", null, LocalDate.now().plusDays(1), Priority.HIGH);
        task.setId(5L);
        task.setCompleted(false);

        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Task result = taskService.markComplete(5L);

        // Assert
        assertThat(result.isCompleted()).isTrue();
        verify(taskRepository).save(task);
    }

    // ------------------------------------------------------------------
    // Test 6: deleteTask throws when the task is missing
    // ------------------------------------------------------------------
    @Test
    void deleteTask_throwsTaskNotFoundException_whenMissing() {
        // Arrange
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.deleteTask(999L))
                .isInstanceOf(TaskNotFoundException.class);

        verify(taskRepository, never()).deleteById(any());
    }
}