package ru.cad.labs;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TaskStore {
    private final TaskRepository tasks;
    private final JdbcTemplate db;
    public TaskStore(TaskRepository tasks, JdbcTemplate db) { this.tasks = tasks; this.db = db; }

    public List<Task> list(String query) {
        return tasks.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderById(query, query);
    }

    public void add(String title, String description) { add(title, description, 3, "Общее"); }

    public Task add(String title, String description, int priority, String category) {
        if (title == null || title.isBlank() || title.length() > 200 || description == null ||
                description.length() > 2000 || priority < 1 || priority > 5 || category == null ||
                category.isBlank() || category.length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Проверьте поля задачи");
        }
        String user = SecurityContextHolder.getContext().getAuthentication().getName();
        long owner = db.queryForObject("SELECT id FROM app_user WHERE username = ?", Long.class, user);
        return tasks.save(new Task(title.strip(), description.strip(), priority, category.strip(), owner));
    }

    public void update(long id, boolean completed) {
        Task task = tasks.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        task.setCompleted(completed);
    }

    public void deadline(long id, java.time.LocalDate date) {
        tasks.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)).setDueDate(date);
    }

    public void delete(long id) { tasks.deleteById(id); }
}
