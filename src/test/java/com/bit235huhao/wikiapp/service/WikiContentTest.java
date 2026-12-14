package com.bit235huhao.wikiapp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional // Roll back each test so the example articles stay unchanged.
class WikiContentTest {

    @Autowired
    private ArticleService articles;

    @Autowired
    private CategoryService categories;

    @Test
    void movingAnArticleMakesItsOldCategorySafeToDelete() {
        long oldId = categories.create("Drafts");
        long newId = categories.create("Notes");
        long articleId = articles.create("A draft", "First version", oldId);

        assertEquals(1, categories.get(oldId).articleCount());
        assertThrows(IllegalArgumentException.class, () -> categories.delete(oldId));

        articles.update(articleId, "A note", "Final version", newId);
        categories.update(newId, "Study notes");
        assertTrue(articles.byCategory(oldId).isEmpty());
        assertEquals(articleId, articles.byCategory(newId).getFirst().id());
        assertEquals("Study notes", articles.get(articleId).category().name());

        categories.delete(oldId);
        assertThrows(NoSuchElementException.class, () -> categories.get(oldId));
        assertEquals("Final version", articles.get(articleId).content());
    }

    @Test
    void invalidArticlesAreRejectedBeforeSaving() {
        long id = categories.create("Examples");
        int before = articles.all().size();

        assertThrows(IllegalArgumentException.class, () -> articles.create("  ", "Body", id));
        assertThrows(IllegalArgumentException.class, () -> articles.create("Title", "\n", id));
        assertThrows(IllegalArgumentException.class, () -> articles.create("Title", "Body", -1L));
        assertEquals(before, articles.all().size());
    }

    @Test
    void titleLimitAndDeletedCategoryAreCheckedOnSave() {
        long categoryId = categories.create("Boundaries");
        String atLimit = "a".repeat(120);
        long id = articles.create(atLimit, "Body", categoryId);
        assertEquals(atLimit, articles.get(id).title());
        assertThrows(IllegalArgumentException.class,
                () -> articles.update(id, atLimit + "b", "Changed", categoryId));
        assertEquals("Body", articles.get(id).content());

        articles.delete(id);
        categories.delete(categoryId);
        // Simulate a form left open while another administrator removed the category.
        assertThrows(IllegalArgumentException.class,
                () -> articles.create("Stale form", "Body", categoryId));
    }

    @Test
    void aDuplicateCategoryCannotOverwriteAnExistingName() {
        categories.create("Patterns");
        long id = categories.create("Examples");
        assertThrows(IllegalArgumentException.class, () -> categories.update(id, "  PATTERNS  "));
        assertEquals("Examples", categories.get(id).name());
    }
}
