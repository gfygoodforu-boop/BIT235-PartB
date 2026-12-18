package com.bit235huhao.wikiapp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Exercise the same stored hash and password check as the login controller.
@SpringBootTest
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService auth;

    @Test
    void markingAccountRequiresTheCorrectPassword() {
        assertTrue(auth.login("1", "1").orElseThrow().admin());
        assertFalse(auth.authenticate("1", "wrong"));
    }

    @Test
    void unknownUsersAndIncompleteCredentialsAreRejected() {
        assertFalse(auth.authenticate("unknown", "1"));
        assertFalse(auth.authenticate("1", "   "));
        assertFalse(auth.authenticate("", "1"));
        assertFalse(auth.authenticate(null, null));
    }

    @Test
    void registrationRejectsInvalidCredentialsWithoutWritingAnAccount() {
        int before = auth.allAccounts().size();
        assertThrows(IllegalArgumentException.class,
                () -> auth.registerUser("two words", "Valid123", "Valid123"));
        assertThrows(IllegalArgumentException.class,
                () -> auth.registerUser("Morgan", "short", "short"));
        assertThrows(IllegalArgumentException.class,
                () -> auth.registerAdmin("Morgan", "Valid123", "Mismatch"));

        // Each euro sign needs three bytes in UTF-8, so 25 of them exceed BCrypt's limit.
        String tooLong = "\u20ac".repeat(25);
        assertThrows(IllegalArgumentException.class,
                () -> auth.registerUser("Morgan", tooLong, tooLong));
        assertEquals(before, auth.allAccounts().size());
    }

    @Test
    void usernamesAreUniqueAcrossBothRolesRegardlessOfCase() {
        auth.registerUser("Jamie", "Reader123", "Reader123");
        assertThrows(IllegalArgumentException.class,
                () -> auth.registerAdmin("JAMIE", "Editor123", "Editor123"));
        assertFalse(auth.login("Jamie", "Reader123").orElseThrow().admin());
        assertFalse(auth.authenticate("Jamie", "Editor123"));
    }
}
