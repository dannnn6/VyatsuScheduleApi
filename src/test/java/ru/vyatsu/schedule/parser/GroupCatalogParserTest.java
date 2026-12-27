package ru.vyatsu.schedule.parser;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GroupCatalogParserTest {

    private final GroupCatalogParser parser = new GroupCatalogParser();

    @Test
    void extractsGroupsAndUniquePeriodsFromLocalHtml() throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/html/catalog.html")) {
            assertNotNull(input);
            GroupCatalog catalog = parser.parse(input.readAllBytes());

            assertTrue(catalog.issues().isEmpty());
            assertEquals(2, catalog.groups().size());
            CatalogGroup group = catalog.groups().getFirst();
            assertEquals("26248", group.externalId());
            assertEquals("ФИб-3301-51-00", group.name());
            assertEquals(2, group.periods().size());
            PublishedPeriod period = group.periods().getFirst();
            assertEquals(1, period.semester());
            assertEquals(LocalDate.of(2026, 12, 7), period.start());
            assertEquals(LocalDate.of(2026, 12, 20), period.end());
            assertEquals("https://old.vyatsu.ru/reports/schedule/Group/26248_1_07122026_20122026.pdf", period.url());
        }
    }

    @Test
    void findsNameInPreviousHtmlElement() throws IOException {
        GroupCatalog catalog = parse("""
            <p>ФИб-3301-51-00</p>
            <p><a href="/reports/schedule/Group/101_1_07122026_20122026.pdf">PDF</a></p>
            <p>ФИб-3301-52-00</p>
            <p><a href="/reports/schedule/Group/102_1_07122026_20122026.pdf">PDF</a></p>
            """);
        assertEquals(List.of("101", "102"), catalog.groups().stream().map(CatalogGroup::externalId).toList());
        assertTrue(catalog.issues().isEmpty());
    }

    @Test
    void reportsInvalidDateWithoutLosingOtherGroups() throws IOException {
        GroupCatalog catalog = parse("""
            <div>ФИб-3301-51-00
              <a href="/reports/schedule/Group/101_1_07122026_20122026.pdf">PDF</a>
            </div>
            <div>ФИб-3301-52-00
              <a href="/reports/schedule/Group/102_1_32122026_20122026.pdf">PDF</a>
            </div>
            """);
        assertEquals(1, catalog.groups().size());
        assertEquals(1, catalog.issues().size());
        assertTrue(catalog.issues().getFirst().contains("Некорректная ссылка"));
    }

    @Test
    void ambiguousGroupNameIsReported() throws IOException {
        GroupCatalog catalog = parse("""
            <div>ФИб-3301-51-00 <a href="/reports/schedule/Group/101_1_07122026_20122026.pdf">PDF</a></div>
            <div>ФИб-3301-52-00 <a href="/reports/schedule/Group/101_1_07122026_20122026.pdf">PDF</a></div>
            <div>ФИб-3301-53-00 <a href="/reports/schedule/Group/102_1_07122026_20122026.pdf">PDF</a></div>
            """);
        assertEquals(1, catalog.groups().size());
        assertEquals("102", catalog.groups().getFirst().externalId());
        assertTrue(catalog.issues().stream().anyMatch(issue -> issue.contains("ID 101")));
    }

    @Test
    void emptyCatalogAndForeignLinksAreRejected() {
        assertThrows(IOException.class, () -> parse("<html><body>Сайт недоступен</body></html>"));
        assertThrows(IOException.class, () -> parse("""
            <div>ФИб-3301-51-00
              <a href="https://example.org/reports/schedule/Group/101_1_07122026_20122026.pdf">PDF</a>
            </div>
            """));
    }

    private GroupCatalog parse(String html) throws IOException {
        return parser.parse(html.getBytes(StandardCharsets.UTF_8));
    }
}
