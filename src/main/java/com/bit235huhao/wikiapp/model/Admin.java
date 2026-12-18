package com.bit235huhao.wikiapp.model;

// Credentials are used only during authentication, never sent to a template.
public record Admin(long id, String username, String passwordHash) {
}
