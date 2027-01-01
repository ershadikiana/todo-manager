package ir.aut.todo.cli;

import ir.aut.todo.exception.ValidationException;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.TaskStatus;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Turns the typed text into values. Business rules are not checked here. */
final class InputParser {

    private InputParser() {
    }

    static long parseId(String text) {
        try {
            return Long.parseLong(normalize(text));
        } catch (NumberFormatException e) {
            throw new ValidationException("شناسه باید عدد صحیح باشد.");
        }
    }

    static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(normalize(text));
        } catch (DateTimeParseException e) {
            throw new ValidationException("تاریخ نامعتبر است؛ نمونهٔ درست: 2027-03-21");
        }
    }

    static Priority parsePriority(String text) {
        return switch (normalize(text)) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new ValidationException("اولویت باید یکی از گزینه‌های 1، 2 یا 3 باشد.");
        };
    }

    static TaskStatus parseStatus(String text) {
        return switch (normalize(text)) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.UNDONE;
            default -> throw new ValidationException("وضعیت باید یکی از گزینه‌های 1 یا 2 باشد.");
        };
    }

    /** Trims the text and turns Persian and Arabic digits into ASCII digits. */
    static String normalize(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.strip().toCharArray()) {
            result.append(Character.isDigit(c) ? (char) ('0' + Character.digit(c, 10)) : c);
        }
        return result.toString();
    }
}
