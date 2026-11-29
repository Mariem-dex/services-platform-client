package tn.services.client;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("mysql-test")
@EnabledIfSystemProperty(named = "mysql.integration", matches = "true")
class MySqlSchemaIntegrationTest {
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void flywayCreatesClientTablesOnMySql() {
        Integer tableCount = jdbc.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = DATABASE()
                  AND table_name IN ('user_account', 'client_profile', 'service_offering',
                                     'appointment', 'review', 'notification')
                """, Integer.class);

        assertThat(tableCount).isEqualTo(6);
    }
}
