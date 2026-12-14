package com.bit235huhao.wikiapp.repository;

import com.bit235huhao.wikiapp.model.Category;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

@Repository
public class CategoryRepository {
    private static final RowMapper<Category> ROW = (rs, row) ->
            new Category(rs.getLong("id"), rs.getString("name"), rs.getInt("article_count"));

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public CategoryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc).withTableName("category")
                .usingColumns("name").usingGeneratedKeyColumns("id");
    }

    // Read from the view for live counts, and write to the underlying category table.
    public List<Category> findAll() {
        return jdbc.query("SELECT * FROM category_summary ORDER BY name", ROW);
    }

    public Optional<Category> findById(long id) {
        return jdbc.query("SELECT * FROM category_summary WHERE id = ?", ROW, id).stream().findFirst();
    }

    public long create(String name) {
        return insert.executeAndReturnKey(Map.of("name", name)).longValue();
    }

    public boolean update(long id, String name) {
        return jdbc.update("UPDATE category SET name = ? WHERE id = ?", name, id) == 1;
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM category WHERE id = ?", id) == 1;
    }
}
