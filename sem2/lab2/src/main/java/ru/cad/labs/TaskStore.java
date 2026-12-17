package ru.cad.labs;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskStore {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextId = 1;

    public synchronized List<Task> list(String query) {
        String term = query.strip().toLowerCase(Locale.ROOT);
        return tasks.values().stream().filter(task ->
            (task.title() + " " + task.description()).toLowerCase(Locale.ROOT).contains(term)).toList();
    }

    public synchronized void add(String title, String description) {
        if (title.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        tasks.put(nextId, new Task(nextId, title.strip(), description.strip(), false, null));
        nextId++;
    }

    public synchronized void update(long id, boolean completed) {
        Task task = tasks.get(id);
        if (task == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        tasks.put(id, new Task(id, task.title(), task.description(), completed, task.dueDate()));
    }

    public synchronized void deadline(long id, java.time.LocalDate dueDate) {
        Task t = tasks.get(id);
        if (t == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        tasks.put(id, new Task(id, t.title(), t.description(), t.completed(), dueDate));
    }

    public synchronized void delete(long id) { tasks.remove(id); }
}
