package ru.vyatsu.schedule.integration;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestPropertySource("classpath:test-db.properties")
abstract class IntegrationTestBase {

    @Autowired
    private DataSource dataSource;

    @Autowired
    protected JdbcTemplate jdbc;

    @BeforeEach
    void clearTestDatabase() throws Exception {
        // Дополнительная защита: очистка разрешена только в нашей H2.
        try (Connection connection = dataSource.getConnection()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:vyatsu_schedule_tests"));
        }
        jdbc.update("DELETE FROM lesson_groups");
        jdbc.update("DELETE FROM lesson_details");
        jdbc.update("DELETE FROM lessons");
        jdbc.update("DELETE FROM study_groups");
        jdbc.update("DELETE FROM teachers");
    }

    protected long count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
    }
}
