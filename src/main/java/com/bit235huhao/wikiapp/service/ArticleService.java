package com.bit235huhao.wikiapp.service;

import com.bit235huhao.wikiapp.model.Article;
import com.bit235huhao.wikiapp.model.Category;
import com.bit235huhao.wikiapp.repository.ArticleRepository;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class ArticleService {
    private static final String INVALID_CATEGORY = "Choose an available category.";
    private final ArticleRepository articles;
    private final CategoryService categories;

    public ArticleService(ArticleRepository articles, CategoryService categories) {
        this.articles = articles;
        this.categories = categories;
    }

    public List<Article> all() {
        return articles.findAll();
    }

    public List<Article> recent(int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("The article limit cannot be negative.");
        }
        return articles.findRecent(limit);
    }

    public List<Article> byCategory(long categoryId) {
        // An empty category is a valid page. A category that does not exist is not.
        categories.get(categoryId);
        return articles.findByCategory(categoryId);
    }

    public List<Article> search(String query) {
        return filter(all(), query);
    }

    public List<Article> searchByCategory(Category category, String query) {
        // The controller has already loaded this category for the page heading.
        return filter(articles.findByCategory(category.id()), query);
    }

    private List<Article> filter(List<Article> candidates, String query) {
        if (query == null || query.isBlank()) {
            return candidates;
        }
        String term = query.strip().toLowerCase(Locale.ROOT);
        return candidates.stream()
                .filter(article -> article.title().toLowerCase(Locale.ROOT).contains(term)
                        || article.content().toLowerCase(Locale.ROOT).contains(term)
                        || article.category().name().toLowerCase(Locale.ROOT).contains(term))
                .toList();
    }

    public Article get(long id) {
        return articles.findById(id).orElseThrow(() -> new NoSuchElementException("Article not found."));
    }

    public long create(String title, String content, Long categoryId) {
        String cleanTitle = requiredText(title, "Title", 120);
        String cleanContent = requiredText(content, "Content", 10000);
        try {
            return articles.create(cleanTitle, cleanContent, requiredCategory(categoryId));
        } catch (DataIntegrityViolationException ex) {
            // A category shown on an open form may have been deleted since the page loaded.
            throw new IllegalArgumentException(INVALID_CATEGORY, ex);
        }
    }

    public void update(long id, String title, String content, Long categoryId) {
        String cleanTitle = requiredText(title, "Title", 120);
        String cleanContent = requiredText(content, "Content", 10000);
        try {
            if (!articles.update(id, cleanTitle, cleanContent, requiredCategory(categoryId))) {
                throw new NoSuchElementException("Article not found.");
            }
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException(INVALID_CATEGORY, ex);
        }
    }

    public void delete(long id) {
        if (!articles.delete(id)) {
            throw new NoSuchElementException("Article not found.");
        }
    }

    private long requiredCategory(Long categoryId) {
        if (categoryId == null || categoryId <= 0) {
            throw new IllegalArgumentException(INVALID_CATEGORY);
        }
        // The database checks that this ID belongs to a real category on insert or update.
        return categoryId;
    }

    private String requiredText(String text, String field, int maxLength) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        // Browsers can submit each textarea newline as two characters. Count it once.
        String clean = text.replace("\r\n", "\n").strip();
        if (clean.length() > maxLength) {
            throw new IllegalArgumentException(field + " must be " + maxLength + " characters or fewer.");
        }
        return clean;
    }
}
