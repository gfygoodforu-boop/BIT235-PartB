package com.bit235huhao.wikiapp.controller;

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

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("articles", articles.recent(6));
        return "home";
    }

    @GetMapping("/articles")
    public String listArticles(@RequestParam(defaultValue = "") String q, Model model) {
        // Return the search term too, so the field keeps its value on the results page.
        model.addAttribute("q", q.strip());
        model.addAttribute("articles", articles.search(q.strip()));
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
    public String readCategory(@PathVariable long id, Model model) {
        // Loading the category first distinguishes a missing category from an empty one.
        model.addAttribute("category", categories.get(id));
        model.addAttribute("articles", articles.byCategory(id));
        return "category";
    }
}
