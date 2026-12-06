package com.community.reporting;

import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;

@Repository
public class PhotoRepository
{
    private final JdbcTemplate jdbcTemplate;

    public PhotoRepository(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(Photo photo)
    {
        String sql = """
            INSERT INTO photos
            (complaint_id, image_data, content_type)
            VALUES (?, ?, ?)
            """;

        jdbcTemplate.update(sql,
            photo.getComplaintId(),
            photo.getImageData(),
            photo.getContentType());
    }

    public List<Long> findIdsByComplaintId(Long complaintId)
    {
        String sql = """
            SELECT id FROM photos
            WHERE complaint_id = ?
            ORDER BY id
            """;

        return jdbcTemplate.queryForList(
            sql, Long.class, complaintId);
    }

    public Photo findById(Long id)
    {
        String sql = """
            SELECT * FROM photos
            WHERE id = ?
            """;

        List<Photo> photos = jdbcTemplate.query(sql,
            (rs, rowNum) -> new Photo(
                rs.getLong("id"),
                rs.getLong("complaint_id"),
                rs.getBytes("image_data"),
                rs.getString("content_type")
            ), id);

        return photos.isEmpty() ? null : photos.get(0);
    }
}
