package com.community.reporting;

import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class ComplaintMessageRepository
{
    private final JdbcTemplate jdbcTemplate;

    public ComplaintMessageRepository(
        JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(ComplaintMessage message)
    {
        String sql = """
            INSERT INTO complaint_messages
            (complaint_id, sender, message, created_at)
            VALUES (?, ?, ?, ?)
            """;

        jdbcTemplate.update(
            sql,
            message.getComplaintId(),
            message.getSender(),
            message.getMessage(),
            message.getCreatedAt().toString()
        );
    }

    public List<ComplaintMessage> findByComplaintId(
        Long complaintId)
    {
        String sql = """
            SELECT * FROM complaint_messages
            WHERE complaint_id = ?
            ORDER BY id ASC
            """;

        return jdbcTemplate.query(
            sql,
            (rs, rowNum) -> new ComplaintMessage(
                rs.getLong("id"),
                rs.getLong("complaint_id"),
                rs.getString("sender"),
                rs.getString("message"),
                LocalDateTime.parse(
                    rs.getString("created_at")
                )
            ),
            complaintId
        );
    }
    public int countAdminMessages(Long complaintId)
{
    String sql = """
        SELECT COUNT(*)
        FROM complaint_messages
        WHERE complaint_id = ?
        AND sender = 'ADMIN'
        """;

    Integer count = jdbcTemplate.queryForObject(
        sql,
        Integer.class,
        complaintId
    );

    return count == null ? 0 : count;
}
}
