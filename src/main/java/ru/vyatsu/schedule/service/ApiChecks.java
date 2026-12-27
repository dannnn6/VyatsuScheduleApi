package ru.vyatsu.schedule.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

final class ApiChecks {

    private ApiChecks() {}

    static ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    // Для изменения или удаления по неуникальному полю.
    static <T> T single(List<T> matches) {
        if (matches.isEmpty()) {
            throw notFound("Запись не найдена");
        }
        if (matches.size() > 1) {
            throw conflict("Найдено несколько записей. Укажите ID.");
        }
        return matches.getFirst();
    }

    static String optionalText(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
