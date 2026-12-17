package ru.cad.labs;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TaskApi {
    public record Input(String title, String description, int priority, String category) {}
    private final TaskStore store;
    public TaskApi(TaskStore store) { this.store = store; }

    @GetMapping
    public List<Task> list() { return store.list(""); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Task add(@RequestBody Input input) {
        return store.add(input.title(), input.description(), input.priority(), input.category());
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { store.delete(id); }
}
