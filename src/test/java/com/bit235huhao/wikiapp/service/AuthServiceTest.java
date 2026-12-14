package com.bit235huhao.wikiapp.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// Exercise the same stored hash and password check as the login controller.
@SpringBootTest
class AuthServiceTest {

    @Autowired
    private AuthService auth;

    @Test
    void markingAccountRequiresTheCorrectPassword() {
        assertTrue(auth.authenticate("1", "1"));
        assertFalse(auth.authenticate("1", "wrong"));
    }

    @Test
    void unknownUsersAndIncompleteCredentialsAreRejected() {
        assertFalse(auth.authenticate("unknown", "1"));
        assertFalse(auth.authenticate("1", "   "));
        assertFalse(auth.authenticate("", "1"));
        assertFalse(auth.authenticate(null, null));
    }
}
