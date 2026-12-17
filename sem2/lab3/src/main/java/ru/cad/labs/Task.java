package ru.cad.labs;

public record Task(long id, String title, String description, boolean completed, java.time.LocalDate dueDate) {}
