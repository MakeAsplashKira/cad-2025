package ru.cad.labs;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderById(String title, String description);
}
