package com.bit235huhao.wikiapp.model;

// Only the username is copied to the session after authentication.
public record Admin(String username, String passwordHash) {
}
