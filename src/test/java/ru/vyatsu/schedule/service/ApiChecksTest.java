package ru.vyatsu.schedule.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApiChecksTest {

    @Test
    void singleReturnsOnlyMatchingRecord() {
        assertEquals("один", ApiChecks.single(List.of("один")));
    }

    @Test
    void singleRejectsNoMatchesAndSeveralMatches() {
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> ApiChecks.single(List.of())).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> ApiChecks.single(List.of("один", "два"))).getStatusCode());
    }

    @Test
    void optionalTextTrimsAndConvertsBlankToNull() {
        assertNull(ApiChecks.optionalText(null));
        assertNull(ApiChecks.optionalText("  "));
        assertEquals("Текст", ApiChecks.optionalText("  Текст  "));
    }
}
