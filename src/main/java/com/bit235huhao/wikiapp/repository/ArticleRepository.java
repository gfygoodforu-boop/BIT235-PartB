package com.bit235huhao.wikiapp.repository;

import com.bit235huhao.wikiapp.model.Article;
import com.bit235huhao.wikiapp.model.Category;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

@Repository
public class ArticleRepository {
    // A single join supplies the category link for each article, even after a rename.
    private static final String SELECT = """
            SELECT a.id, a.title, a.content, a.updated_at, a.category_id, c.name, c.article_count
            FROM article a JOIN category_summary c ON a.category_id = c.id
            """;
    private static final String NEWEST_FIRST = " ORDER BY a.updated_at DESC, a.id DESC";
    private static final RowMapper<Article> ROW = (rs, row) -> {
        Category category = new Category(rs.getLong("category_id"), rs.getString("name"),
                rs.getInt("article_count"));
        return new Article(rs.getLong("id"), rs.getString("title"), rs.getString("content"),
                category, rs.getTimestamp("updated_at").toLocalDateTime());
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public ArticleRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc).withTableName("article")
                .usingColumns("title", "content", "category_id").usingGeneratedKeyColumns("id");
    }

    public List<Article> findAll() {
        return jdbc.query(SELECT + NEWEST_FIRST, ROW);
    }

    public List<Article> findRecent(int limit) {
        return jdbc.query(SELECT + NEWEST_FIRST + " LIMIT ?", ROW, limit);
    }

    public List<Article> findByCategory(long categoryId) {
        return jdbc.query(SELECT + " WHERE a.category_id = ?" + NEWEST_FIRST, ROW, categoryId);
    }

    public Optional<Article> findById(long id) {
        return jdbc.query(SELECT + " WHERE a.id = ?", ROW, id).stream().findFirst();
    }

    public long create(String title, String content, long categoryId) {
        return insert.executeAndReturnKey(Map.of(
                "title", title, "content", content, "category_id", categoryId)).longValue();
    }

    public boolean update(long id, String title, String content, long categoryId) {
        // Only the fixed SQL goes in the statement. User values are bound separately.
        return jdbc.update("""
                UPDATE article SET title = ?, content = ?, category_id = ?, updated_at = LOCALTIMESTAMP
                WHERE id = ?
                """, title, content, categoryId, id) == 1;
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM article WHERE id = ?", id) == 1;
    }
}
