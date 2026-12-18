package com.bit235huhao.wikiapp.repository;

import com.bit235huhao.wikiapp.model.Account;
import com.bit235huhao.wikiapp.model.Admin;
import com.bit235huhao.wikiapp.model.User;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AccountRepository {
    private static final RowMapper<Account> ACCOUNT = (rs, row) -> new Account(
            rs.getLong("id"), rs.getString("username"), rs.getBoolean("is_admin"));

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public AccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc).withTableName("wiki_account")
                .usingColumns("username").usingGeneratedKeyColumns("id");
    }

    public Optional<Admin> findAdmin(String username) {
        return jdbc.query("""
                SELECT a.id, a.username, d.password_hash FROM wiki_account a
                JOIN admin d ON d.username = a.username WHERE a.username = ?
                """, (rs, row) -> new Admin(rs.getLong("id"), rs.getString("username"),
                rs.getString("password_hash")), username).stream().findFirst();
    }

    public Optional<User> findUser(String username) {
        return jdbc.query("""
                SELECT a.id, a.username, u.password_hash FROM wiki_account a
                JOIN wiki_user u ON u.username = a.username WHERE a.username = ?
                """, (rs, row) -> new User(rs.getLong("id"), rs.getString("username"),
                rs.getString("password_hash")), username).stream().findFirst();
    }

    public List<Account> findAll() {
        return jdbc.query("SELECT * FROM account_summary ORDER BY is_admin DESC, username", ACCOUNT);
    }

    public Optional<Account> findById(long id) {
        return jdbc.query("SELECT * FROM account_summary WHERE id = ?", ACCOUNT, id)
                .stream().findFirst();
    }

    // A failed credential insert also rolls back the reserved name.
    @Transactional
    public Account create(String username, String hash, boolean admin) {
        long id = insert.executeAndReturnKey(Map.of("username", username)).longValue();
        if (admin) {
            jdbc.update("INSERT INTO admin (username, password_hash) VALUES (?, ?)", username, hash);
        } else {
            jdbc.update("INSERT INTO wiki_user (username, password_hash) VALUES (?, ?)", username, hash);
        }
        return new Account(id, username, admin);
    }

    public boolean delete(long id) {
        // The matching credential row is removed by ON DELETE CASCADE.
        return jdbc.update("DELETE FROM wiki_account WHERE id = ?", id) == 1;
    }
}
