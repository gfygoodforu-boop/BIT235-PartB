package com.bit235huhao.wikiapp.model;

// The count comes from the linked articles, so editors never have to maintain it.
public record Category(long id, String name, int articleCount) {
}
