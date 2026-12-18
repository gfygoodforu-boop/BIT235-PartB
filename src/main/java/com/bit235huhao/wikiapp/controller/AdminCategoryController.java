package com.bit235huhao.wikiapp.controller;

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
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CategoryService categories;

    public AdminCategoryController(CategoryService categories) {
        this.categories = categories;
    }

    @GetMapping
    public String list(Model model) {
        return categoryList(model, false);
    }

    @GetMapping("/delete")
    public String deleteList(Model model) {
        return categoryList(model, true);
    }

    private String categoryList(Model model, boolean deleteMode) {
        model.addAttribute("deleteMode", deleteMode);
        model.addAttribute("categories", categories.all());
        return "admin/categories";
    }

    @GetMapping("/new")
    public String newCategory(Model model) {
        return form(model, null, "");
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        return form(model, id, categories.get(id).name());
    }

    // Both operations use the same form. Only an edit has an existing category ID.
    @PostMapping({"/new", "/{id}/edit"})
    public String save(@PathVariable(required = false) Long id,
                       @RequestParam(defaultValue = "") String name,
                       Model model, RedirectAttributes redirect) {
        try {
            if (id == null) {
                categories.create(name);
                redirect.addFlashAttribute("message", "Category created.");
            } else {
                categories.update(id, name);
                redirect.addFlashAttribute("message", "Category updated.");
            }
            return "redirect:/admin/categories";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return form(model, id, name);
        }
    }

    private String form(Model model, Long id, String name) {
        model.addAttribute("id", id);
        model.addAttribute("name", name);
        return "admin/category-form";
    }

    @GetMapping("/{id}/delete")
    public String confirmDelete(@PathVariable long id, Model model) {
        model.addAttribute("category", categories.get(id));
        return "admin/category-delete";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, Model model, RedirectAttributes redirect) {
        try {
            categories.delete(id);
            redirect.addFlashAttribute("message", "Category deleted.");
            return "redirect:/admin/categories";
        } catch (IllegalArgumentException ex) {
            // A new article may have joined the category since the confirmation page loaded.
            model.addAttribute("error", ex.getMessage());
            return confirmDelete(id, model);
        }
    }
}
