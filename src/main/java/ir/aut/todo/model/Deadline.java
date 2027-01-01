package ir.aut.todo.model;

import ir.aut.todo.exception.ValidationException;

import java.time.LocalDate;
import java.util.Objects;

/** Value object: the Gregorian due date of a task. */
public record Deadline(LocalDate date) {

    public Deadline {
        Objects.requireNonNull(date, "date");
    }

    /**
     * Creates a deadline that is being recorded today.
     * The "today or later" rule only holds at this moment; a stored deadline may become overdue.
     */
    public static Deadline recordedOn(LocalDate today, LocalDate date) {
        if (date.isBefore(today)) {
            throw new ValidationException("مهلت نمی‌تواند قبل از امروز باشد.");
        }
        return new Deadline(date);
    }

    public boolean hasPassed(LocalDate today) {
        return date.isBefore(today);
    }
}
