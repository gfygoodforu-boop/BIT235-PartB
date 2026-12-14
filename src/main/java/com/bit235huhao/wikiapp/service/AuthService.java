package com.bit235huhao.wikiapp.service;

import com.bit235huhao.wikiapp.repository.AdminRepository;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AdminRepository admins;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(AdminRepository admins) {
        this.admins = admins;
    }

    public boolean authenticate(String username, String password) {
        // BCrypt has a 72-byte input limit. Never trim or truncate a password to make it fit.
        if (username == null || username.isBlank() || username.length() > 50
                || password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return false;
        }
        // matches reads the salt and work factor from the stored hash.
        return admins.findByUsername(username.strip())
                .map(admin -> passwordEncoder.matches(password, admin.passwordHash()))
                .orElse(false);
    }
}
