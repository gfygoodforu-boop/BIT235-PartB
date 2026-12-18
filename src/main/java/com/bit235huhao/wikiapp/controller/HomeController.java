package com.bit235huhao.wikiapp.controller;

import com.bit235huhao.wikiapp.model.Category;
import com.bit235huhao.wikiapp.service.ArticleService;
import com.bit235huhao.wikiapp.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

// These reading routes are available to visitors and administrators alike.
@Controller
public class HomeController {

    private final ArticleService articles;
    private final CategoryService categories;

    public HomeController(ArticleService articles, CategoryService categories) {
        this.articles = articles;
        this.categories = categories;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("articles", articles.recent(6));
        return "home";
    }

    @GetMapping("/articles")
    public String listArticles(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("q", q.strip());
        model.addAttribute("categories", categories.all());
        model.addAttribute("articles", articles.search(q));
        return "articles";
    }

    @GetMapping("/articles/{id}")
    public String readArticle(@PathVariable long id, Model model) {
        model.addAttribute("article", articles.get(id));
        return "article";
    }

    @GetMapping("/categories")
    public String listCategories(Model model) {
        model.addAttribute("categories", categories.all());
        return "categories";
    }

    @GetMapping("/categories/{id}")
    public String readCategory(@PathVariable long id, @RequestParam(defaultValue = "") String q,
                               Model model) {
        // Loading the category first distinguishes a missing category from an empty one.
        Category category = categories.get(id);
        model.addAttribute("category", category);
        model.addAttribute("q", q.strip());
        model.addAttribute("categories", categories.all());
        model.addAttribute("articles", articles.searchByCategory(category, q));
        return "category";
    }
}
