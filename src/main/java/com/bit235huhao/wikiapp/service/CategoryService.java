package com.bit235huhao.wikiapp.service;

import com.bit235huhao.wikiapp.model.Category;
import com.bit235huhao.wikiapp.repository.CategoryRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {
    private static final String DUPLICATE = "A category with that name already exists.";
    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    public List<Category> all() {
        return categories.findAll();
    }

    public Category get(long id) {
        return categories.findById(id).orElseThrow(() -> new NoSuchElementException("Category not found."));
    }

    public long create(String name) {
        try {
            return categories.create(validName(name));
        } catch (DuplicateKeyException ex) {
            // H2 enforces the case-insensitive unique name, even for simultaneous saves.
            throw new IllegalArgumentException(DUPLICATE, ex);
        }
    }

    public void update(long id, String name) {
        try {
            if (!categories.update(id, validName(name))) {
                throw new NoSuchElementException("Category not found.");
            }
        } catch (DuplicateKeyException ex) {
            throw new IllegalArgumentException(DUPLICATE, ex);
        }
    }

    public void delete(long id) {
        try {
            if (!categories.delete(id)) {
                throw new NoSuchElementException("Category not found.");
            }
        } catch (DataIntegrityViolationException ex) {
            // The foreign key prevents a category deletion from orphaning articles.
            throw new IllegalArgumentException("Move or delete the articles in this category first.", ex);
        }
    }

    private String validName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Enter a category name.");
        }
        String clean = name.strip();
        if (clean.length() > 50) {
            throw new IllegalArgumentException("Use 50 characters or fewer for the category name.");
        }
        return clean;
    }
}
