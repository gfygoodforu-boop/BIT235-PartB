package com.bit235huhao.wikiapp.model;

// Credentials for an ordinary reader, stored separately from administrator credentials.
public record User(long id, String username, String passwordHash) {
}
