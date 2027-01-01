package todo.model;

import java.time.LocalDate;

public record TaskDraft(String title, Priority priority, LocalDate due) {}
