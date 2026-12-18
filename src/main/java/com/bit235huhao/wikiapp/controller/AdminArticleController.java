package com.bit235huhao.wikiapp.controller;

import com.bit235huhao.wikiapp.model.Article;
import com.bit235huhao.wikiapp.service.ArticleService;
import com.bit235huhao.wikiapp.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminArticleController {

    private final ArticleService articles;
    private final CategoryService categories;

    public AdminArticleController(ArticleService articles, CategoryService categories) {
        this.articles = articles;
        this.categories = categories;
    }

    @GetMapping
    public String dashboard() {
        return "redirect:/admin/articles";
    }

    @GetMapping("/articles")
    public String list(Model model) {
        return articleList(model, false);
    }

    @GetMapping("/articles/delete")
    public String deleteList(Model model) {
        return articleList(model, true);
    }

    private String articleList(Model model, boolean deleteMode) {
        model.addAttribute("deleteMode", deleteMode);
        model.addAttribute("articles", articles.all());
        return "admin/articles";
    }

    @GetMapping("/articles/new")
    public String newArticle(Model model) {
        return form(model, null, "", "", null);
    }

    @GetMapping("/articles/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        Article article = articles.get(id);
        return form(model, id, article.title(), article.content(), article.category().id());
    }

    // Only the edit URL supplies an ID. A hidden field cannot change which article is edited.
    @PostMapping({"/articles/new", "/articles/{id}/edit"})
    public String save(@PathVariable(required = false) Long id,
                       @RequestParam(defaultValue = "") String title,
                       @RequestParam(defaultValue = "") String content,
                       @RequestParam(defaultValue = "") String categoryId,
                       Model model, RedirectAttributes redirect) {
        Long selected = null;
        try {
            if (!categoryId.isBlank()) {
                selected = Long.valueOf(categoryId);
            }
            if (id == null) {
                articles.create(title, content, selected);
                redirect.addFlashAttribute("message", "Article created.");
            } else {
                articles.update(id, title, content, selected);
                redirect.addFlashAttribute("message", "Article updated.");
            }
            // Refreshing the list after a redirect cannot resubmit the article.
            return "redirect:/admin/articles";
        } catch (NumberFormatException ex) {
            model.addAttribute("error", "Choose a valid category.");
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        // Keep the submitted text so that the admin can correct a mistake without retyping.
        return form(model, id, title, content, selected);
    }

    private String form(Model model, Long id, String title, String content, Long categoryId) {
        model.addAttribute("id", id);
        model.addAttribute("title", title);
        model.addAttribute("content", content);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("categories", categories.all());
        return "admin/article-form";
    }

    // Following a link only displays the confirmation page. Only a POST can delete.
    @GetMapping("/articles/{id}/delete")
    public String confirmDelete(@PathVariable long id, Model model) {
        model.addAttribute("article", articles.get(id));
        return "admin/article-delete";
    }

    @PostMapping("/articles/{id}/delete")
    public String delete(@PathVariable long id, Model model, RedirectAttributes redirect) {
        try {
            articles.delete(id);
            redirect.addFlashAttribute("message", "Article deleted.");
            return "redirect:/admin/articles";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return confirmDelete(id, model);
        }
    }
}
