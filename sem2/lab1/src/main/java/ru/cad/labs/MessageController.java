package ru.cad.labs;

import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class MessageController {
    private final List<String> messages = new ArrayList<>();

    @GetMapping("/")
    public String home() { return "Hello, World!"; }

    @GetMapping("/messages")
    public synchronized List<String> list() { return List.copyOf(messages); }

    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public synchronized void add(@RequestBody String message) {
        if (message.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пустое сообщение");
        messages.add(message);
    }

    @PutMapping("/messages/{index}")
    public synchronized void update(@PathVariable int index, @RequestBody String message) {
        check(index);
        messages.set(index, message);
    }

    @DeleteMapping("/messages/{index}")
    public synchronized void delete(@PathVariable int index) {
        check(index);
        messages.remove(index);
    }

    @GetMapping("/messages/{index}")
    public synchronized String getMessageByIndex(@PathVariable int index) {
        check(index);
        return messages.get(index);
    }

    private void check(int index) {
        if (index < 0 || index >= messages.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Нет сообщения с таким индексом");
        }
    }
}
