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

        Long id = jdbcTemplate.queryForObject
        (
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
    public boolean updateStatus(Long id, String status,LocalDateTime resolvedAt)
{
   String sql = """
    UPDATE complaints
    SET status = ?,
        resolved_at = CASE
            WHEN ? IS NULL THEN NULL
            ELSE COALESCE(resolved_at, ?)
        END
    WHERE id = ?
    """;
    int rowsUpdated = jdbcTemplate.update(
    sql,
    status,
    resolvedAt == null ? null : resolvedAt.toString(),
    resolvedAt == null ? null : resolvedAt.toString(),
    id
);
   return rowsUpdated > 0;
}
    public int deleteExpiredComplaints(LocalDateTime cutoff)
    {
        String sql = """
            DELETE FROM complaints
            WHERE status = 'RESOLVED'
            AND resolved_at IS NOT NULL
            AND julianday(resolved_at) <= julianday(?)
            """;

        return jdbcTemplate.update(
            sql, cutoff.toString()
        );
    }
        public int renewUnresolvedComplaints(LocalDateTime now)
    {
        LocalDateTime cutoff = now.minusDays(30);

        String sql = """
            INSERT INTO complaint_renewals
            (complaint_id, last_renewed_at, renewal_count)

            SELECT c.id, ?, 1
            FROM complaints c
            LEFT JOIN complaint_renewals r
            ON c.id = r.complaint_id

            WHERE c.status IN ('PENDING', 'IN_PROGRESS')
            AND julianday(
                COALESCE(r.last_renewed_at, c.created_at)
            ) <= julianday(?)

            ON CONFLICT(complaint_id) DO UPDATE SET
                last_renewed_at = excluded.last_renewed_at,
                renewal_count = renewal_count + 1
            """;

        return jdbcTemplate.update(
            sql,
            now.toString(),
            cutoff.toString()
        );
    }
        public boolean existsDuplicate(String category, String location, String description)
    {
        String sql = """
            SELECT COUNT(*)
            FROM complaints
            WHERE LOWER(category) = LOWER(?)
            AND LOWER(location) = LOWER(?)
            AND LOWER(description) = LOWER(?)
            AND status IN ('PENDING', 'IN_PROGRESS')
            """;

        Integer count = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            category,
            location,
            description
        );

        return count != null && count > 0;
    }
        public void saveTrackingInformation(
        Long complaintId, String trackingCode, String email)
    {
        String sql = """
            INSERT INTO complaint_tracking
            (complaint_id, tracking_code, email)
            VALUES (?, ?, ?)
            """;

        jdbcTemplate.update(
            sql, complaintId, trackingCode, email
        );
    }

    public String findStatusByTrackingCode(String trackingCode)
    {
        String sql = """
            SELECT c.status
            FROM complaints c
            JOIN complaint_tracking t
            ON c.id = t.complaint_id
            WHERE t.tracking_code = ?
            """;

        List<String> results = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> rs.getString("status"),
            trackingCode
        );

        return results.isEmpty() ? null : results.get(0);
    }
        public String findEmailByComplaintId(Long complaintId)
    {
        String sql = """
            SELECT email
            FROM complaint_tracking
            WHERE complaint_id = ?
            """;

        List<String> results = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> rs.getString("email"),
            complaintId
        );

        return results.isEmpty() ? null : results.get(0);
    }
    public Long findComplaintIdByTrackingCode(String trackingCode)
{
    String sql = """
        SELECT complaint_id
        FROM complaint_tracking
        WHERE tracking_code = ?
        """;

    List<Long> results = jdbcTemplate.query(
        sql,
        (rs, rowNum) -> rs.getLong("complaint_id"),
        trackingCode
    );

    return results.isEmpty() ? null : results.get(0);
}
}