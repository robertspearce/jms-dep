package com.neasden.jmsapp.service;

import com.neasden.jmsapp.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class StatusServiceIntegrationTest {

    @Autowired
    private StatusService statusService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanTable() {
        jdbcTemplate.update("DELETE FROM mediamanager.status");
    }

    @Test
    void shouldInsertNewRecord() {
        statusService.upsertStatus(100L);

        var rows = jdbcTemplate.queryForList(
                "SELECT id, last_access FROM mediamanager.status WHERE id = ?", 100L);
        assertThat(rows).hasSize(1);
        assertThat(rows.get(0).get("last_access")).isNotNull();
    }

    @Test
    void shouldUpdateExistingRecord() {
        jdbcTemplate.update(
                "INSERT INTO mediamanager.status (id, last_access) VALUES (?, '2020-01-01 00:00:00')", 200L);

        statusService.upsertStatus(200L);

        var rows = jdbcTemplate.queryForList(
                "SELECT id, last_access FROM mediamanager.status WHERE id = ?", 200L);
        assertThat(rows).hasSize(1);

        var lastAccess = rows.get(0).get("last_access");
        assertThat(lastAccess).isNotNull();
        assertThat(lastAccess.toString()).doesNotStartWith("2020-");
    }
}
