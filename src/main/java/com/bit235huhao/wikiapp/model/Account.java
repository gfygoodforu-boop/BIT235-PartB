package com.bit235huhao.wikiapp.model;

// The session and the account directory only need this password-free projection.
public record Account(long id, String username, boolean admin) {
}
