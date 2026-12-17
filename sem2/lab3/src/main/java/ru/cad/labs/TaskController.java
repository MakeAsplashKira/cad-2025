package ru.cad.labs;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class TaskController {
    private final TaskStore store;
    public TaskController(TaskStore store) { this.store = store; }

    @GetMapping("/")
    public String home(Model model) {
        return show("", model);
    }

    @GetMapping("/search")
    public String show(@RequestParam(defaultValue = "") String query, Model model) {
        model.addAttribute("tasks", store.list(query));
        model.addAttribute("query", query);
        return "index";
    }

    @PostMapping("/addTask")
    public String add(@RequestParam String title, @RequestParam String description) {
        store.add(title, description);
        return "redirect:/";
    }

    @PostMapping("/updateTask/{id}")
    public String update(@PathVariable long id, @RequestParam boolean completed) {
        store.update(id, completed);
        return "redirect:/";
    }

    @PostMapping("/deadline/{id}")
    public String deadline(@PathVariable long id, @RequestParam java.time.LocalDate dueDate) {
        store.deadline(id, dueDate);
        return "redirect:/";
    }

    @PostMapping("/deleteTask/{id}")
    public String delete(@PathVariable long id) {
        store.delete(id);
        return "redirect:/";
    }
}
