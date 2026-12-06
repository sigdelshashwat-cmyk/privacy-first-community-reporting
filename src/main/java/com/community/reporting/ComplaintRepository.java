package com.community.reporting;

import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.time.LocalDateTime;

@Repository
public class ComplaintRepository
{
    private final JdbcTemplate jdbcTemplate;

    public ComplaintRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(Complaint complaint)
    {
        String sql = """
            INSERT INTO complaints
            (category, location, description, status, created_at)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id
            """;

        Long id = jdbcTemplate.queryForObject(
            sql,
            Long.class,
            complaint.getCategory(),
            complaint.getLocation(),
            complaint.getDescription(),
            complaint.getStatus(),
            complaint.getCreatedAt().toString()
        );

        complaint.setId(id);
    }

    public List<Complaint> findAll()
    {
        String sql = "SELECT * FROM complaints ORDER BY id";

        return jdbcTemplate.query(sql, (rs, rowNum) ->
            new Complaint(
                rs.getLong("id"),
                rs.getString("category"),
                rs.getString("location"),
                rs.getString("description"),
                rs.getString("status"),
                LocalDateTime.parse(rs.getString("created_at")),
                rs.getString("resolved_at") == null
                    ? null
                    : LocalDateTime.parse(rs.getString("resolved_at"))
            )
        );
    }
}