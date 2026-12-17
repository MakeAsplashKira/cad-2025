package ru.cad.labs;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tasks")
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String description;
    private boolean completed;
    private Instant createdAt;
    private java.time.LocalDate dueDate;
    public java.time.LocalDate getDueDate() { return dueDate; }
    void setDueDate(java.time.LocalDate dueDate) { this.dueDate = dueDate; }
    private int priority;
    private String category;
    private long ownerId;

    protected Task() {}
    Task(String title, String description, int priority, String category, long ownerId) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.ownerId = ownerId;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return completed; }
    public Instant getCreatedAt() { return createdAt; }
    public int getPriority() { return priority; }
    public String getCategory() { return category; }
    public long getOwnerId() { return ownerId; }
    void setCompleted(boolean completed) { this.completed = completed; }
}
