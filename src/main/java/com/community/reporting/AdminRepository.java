package com.community.reporting;

import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;

@Repository
public class AdminRepository
{
    private final JdbcTemplate jdbcTemplate;

    public AdminRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsByUsername(String username)
    {
        String sql = """
            SELECT COUNT(*) FROM admins
            WHERE username = ?
            """;

        Integer count = jdbcTemplate.queryForObject(
            sql, Integer.class, username
        );

        return count != null && count > 0;
    }

    public void saveAdmin(String username, String passwordHash)
    {
        String sql = """
            INSERT INTO admins
            (username, password_hash, role)
            VALUES (?, ?, 'ADMIN')
            """;

        jdbcTemplate.update(sql, username, passwordHash);
    }

    public String findPasswordHash(String username)
    {
        String sql = """
            SELECT password_hash FROM admins
            WHERE username = ?
            """;

        List<String> results = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> rs.getString("password_hash"),
            username
        );

        return results.isEmpty() ? null : results.get(0);
    }
}
