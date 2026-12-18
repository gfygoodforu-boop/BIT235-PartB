package com.bit235huhao.wikiapp.controller;

import com.bit235huhao.wikiapp.model.Account;
import com.bit235huhao.wikiapp.service.AuthService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminAccountController {
    private final AuthService auth;

    public AdminAccountController(AuthService auth) {
        this.auth = auth;
    }

    @GetMapping("/users")
    public String list(Model model) {
        var accounts = auth.allAccounts();
        Map<String, List<Account>> groups = new LinkedHashMap<>();
        groups.put("Administrators", accounts.stream().filter(Account::admin).toList());
        groups.put("Users", accounts.stream().filter(a -> !a.admin()).toList());
        model.addAttribute("groups", groups);
        return "admin/users";
    }

    @GetMapping("/register")
    public String showForm() {
        return "admin/register";
    }

    @PostMapping("/register")
    public String addAdmin(@RequestParam(defaultValue = "") String username,
                           @RequestParam(defaultValue = "") String password,
                           @RequestParam(defaultValue = "") String confirmPassword,
                           Model model, RedirectAttributes redirect) {
        try {
            Account added = auth.registerAdmin(username, password, confirmPassword);
            redirect.addFlashAttribute("message", "Administrator " + added.username() + " added.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("username", username);
            model.addAttribute("error", ex.getMessage());
            return "admin/register";
        }
    }

    @GetMapping("/users/{id}/delete")
    public String confirmDelete(@PathVariable long id, Model model) {
        model.addAttribute("target", auth.getAccount(id));
        return "admin/user-delete";
    }

    @PostMapping("/users/{id}/delete")
    public String delete(@PathVariable long id, @SessionAttribute("account") Account current,
                         Model model, RedirectAttributes redirect) {
        try {
            // The acting administrator's ID comes from the session, never from the form.
            Account target = auth.getAccount(id);
            auth.deleteAccount(id, current.id());
            redirect.addFlashAttribute("message", "Account " + target.username() + " deleted.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return confirmDelete(id, model);
        }
    }
}
