package com.inika.task_manager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void saveAndFindById_returnsSameFields() {
        // Arrange
        Task task = new Task("Learn JPA", "Derived queries", LocalDate.now().plusDays(3), Priority.HIGH);
        task.setCompleted(false);

        // Act
        Task saved = taskRepository.save(task);
        Task found = taskRepository.findById(saved.getId()).orElseThrow();

        // Assert
        assertThat(found.getId()).isNotNull();
        assertThat(found.getTitle()).isEqualTo("Learn JPA");
        assertThat(found.getDescription()).isEqualTo("Derived queries");
        assertThat(found.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(found.isCompleted()).isFalse();
    }
    @Test
    void findByCompleted_returnsOnlyIncompleteTasks() {
    // Arrange
    Task active1 = new Task("Active 1", null, LocalDate.now().plusDays(1), Priority.LOW);
    active1.setCompleted(false);

    Task active2 = new Task("Active 2", null, LocalDate.now().plusDays(2), Priority.HIGH);
    active2.setCompleted(false);

    Task done = new Task("Done", null, LocalDate.now().plusDays(1), Priority.MEDIUM);
    done.setCompleted(true);

    taskRepository.save(active1);
    taskRepository.save(active2);
    taskRepository.save(done);

    // Act
    List<Task> result = taskRepository.findByCompleted(false);

    // Assert
    assertThat(result).hasSize(2);
    assertThat(result).extracting(Task::getTitle)
            .containsExactlyInAnyOrder("Active 1", "Active 2");
}

@Test
void findByPriority_returnsOnlyHighPriorityTasks() {
    // Arrange
    Task high1 = new Task("High 1", null, LocalDate.now().plusDays(1), Priority.HIGH);
    Task high2 = new Task("High 2", null, LocalDate.now().plusDays(2), Priority.HIGH);
    Task medium = new Task("Medium", null, LocalDate.now().plusDays(1), Priority.MEDIUM);
    Task low = new Task("Low", null, LocalDate.now().plusDays(1), Priority.LOW);

    taskRepository.save(high1);
    taskRepository.save(high2);
    taskRepository.save(medium);
    taskRepository.save(low);

    // Act
    List<Task> result = taskRepository.findByPriority(Priority.HIGH);

    // Assert
    assertThat(result).hasSize(2);
    assertThat(result).allMatch(t -> t.getPriority() == Priority.HIGH);
    assertThat(result).extracting(Task::getTitle)
            .containsExactlyInAnyOrder("High 1", "High 2");
}

}