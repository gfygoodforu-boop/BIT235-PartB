package com.bit235huhao.wikiapp.repository;

import com.bit235huhao.wikiapp.model.Admin;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminRepository {
    private final JdbcTemplate jdbc;

    public AdminRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Admin> findByUsername(String username) {
        // The placeholder keeps the submitted value separate from the SQL statement.
        return jdbc.query("SELECT username, password_hash FROM admin WHERE username = ?",
                (rs, row) -> new Admin(rs.getString("username"), rs.getString("password_hash")),
                username).stream().findFirst();
    }
}
