package com.linkesti;

import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "LINKESTI_TEST_DB_URL", matches = ".+")
@Transactional
abstract class PostgresTestSupport {
    @DynamicPropertySource
    static void testDatabase(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", () -> System.getenv("LINKESTI_TEST_DB_URL"));
        properties.add("spring.datasource.username", () -> System.getenv("LINKESTI_TEST_DB_USER"));
        properties.add("spring.datasource.password", () -> System.getenv("LINKESTI_TEST_DB_PASSWORD"));
    }
}
