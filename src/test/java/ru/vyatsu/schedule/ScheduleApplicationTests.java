package ru.vyatsu.schedule;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.mockito.MockedStatic;
import org.springframework.test.context.TestPropertySource;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;

@SpringBootTest
@TestPropertySource("classpath:test-db.properties")
class ScheduleApplicationTests {

    @Autowired
    private DataSource dataSource;

    @Test
    void mainDelegatesToSpringApplication() {
        String[] args = {"--server.port=0"};

        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            ScheduleApplication.main(args);
            spring.verify(() -> SpringApplication.run(ScheduleApplication.class, args));
        }
    }

    @Test
    void contextLoadsWithTestDatabase() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:vyatsu_schedule_tests"));
        }
    }
}
