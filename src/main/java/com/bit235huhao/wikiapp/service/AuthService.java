package com.bit235huhao.wikiapp.service;

import com.bit235huhao.wikiapp.model.Account;
import com.bit235huhao.wikiapp.model.Admin;
import com.bit235huhao.wikiapp.repository.AccountRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AccountRepository accounts;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(11);

    public AuthService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public boolean authenticate(String username, String password) {
        return login(username, password).isPresent();
    }

    public Optional<Account> login(String username, String password) {
        // The short marking account is valid for login, but not for new registrations.
        if (username == null || !username.strip().matches("[A-Za-z0-9_-]{1,30}")
                || !validPasswordInput(password)) {
            return Optional.empty();
        }
        String name = username.strip();
        Optional<Admin> admin = accounts.findAdmin(name);
        if (admin.isPresent()) {
            return admin.filter(a -> passwordEncoder.matches(password, a.passwordHash()))
                    .map(a -> new Account(a.id(), a.username(), true));
        }
        return accounts.findUser(name)
                .filter(u -> passwordEncoder.matches(password, u.passwordHash()))
                .map(u -> new Account(u.id(), u.username(), false));
    }

    // Each controller chooses its own registration method. A form cannot choose its role.
    public Account registerUser(String username, String password, String confirmPassword) {
        return register(username, password, confirmPassword, false);
    }

    public Account registerAdmin(String username, String password, String confirmPassword) {
        return register(username, password, confirmPassword, true);
    }

    private Account register(String username, String password, String confirmPassword, boolean admin) {
        String name = username == null ? "" : username.strip();
        if (!name.matches("[A-Za-z0-9_-]{3,30}")) {
            throw new IllegalArgumentException(
                    "Use 3 to 30 letters (A-Z), numbers, underscores or hyphens for the username.");
        }
        if (!validPasswordInput(password) || password.codePointCount(0, password.length()) < 6) {
            throw new IllegalArgumentException(
                    "Use 6 to 72 characters for the password, up to 72 UTF-8 bytes.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("The passwords do not match.");
        }
        try {
            return accounts.create(name, passwordEncoder.encode(password), admin);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("That username is already taken.");
        }
    }

    private boolean validPasswordInput(String password) {
        // Never trim or truncate the password to fit BCrypt's 72-byte limit.
        return password != null && !password.isBlank() && password.length() <= 72
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    public List<Account> allAccounts() {
        return accounts.findAll();
    }

    public Account getAccount(long id) {
        return accounts.findById(id).orElseThrow(() -> new NoSuchElementException("Account not found."));
    }

    public boolean isCurrent(Account account) {
        return accounts.findById(account.id()).filter(account::equals).isPresent();
    }

    public void deleteAccount(long id, long currentId) {
        Account target = getAccount(id);
        if (!getAccount(currentId).admin()) {
            throw new IllegalArgumentException("Only administrators can delete accounts.");
        }
        if (id == currentId) {
            throw new IllegalArgumentException("You cannot delete your own account.");
        }
        if ("1".equals(target.username())) {
            throw new IllegalArgumentException("The marking account cannot be deleted.");
        }
        if (!accounts.delete(id)) {
            throw new NoSuchElementException("Account not found.");
        }
    }
}
