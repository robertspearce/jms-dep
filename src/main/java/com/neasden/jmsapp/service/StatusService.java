package com.neasden.jmsapp.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class StatusService {

    private static final String UPSERT_SQL = """
            INSERT INTO mediamanager.status (id, last_access)
            VALUES (?, CURRENT_TIMESTAMP)
            ON DUPLICATE KEY UPDATE last_access = CURRENT_TIMESTAMP
            """;

    private final JdbcTemplate jdbcTemplate;

    public StatusService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void upsertStatus(long id) {
        jdbcTemplate.update(UPSERT_SQL, id);
    }
}
