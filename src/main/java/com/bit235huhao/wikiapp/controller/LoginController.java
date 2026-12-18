package com.bit235huhao.wikiapp.controller;

import com.bit235huhao.wikiapp.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {
    private final AuthService auth;

    public LoginController(AuthService auth) {
        this.auth = auth;
    }

    @GetMapping("/login")
    public String showLoginForm(HttpSession session) {
        return session.getAttribute("account") == null ? "login" : "redirect:/home";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam(defaultValue = "") String username,
                               @RequestParam(defaultValue = "") String password,
                               HttpServletRequest request, Model model) {
        var account = auth.login(username, password);
        if (account.isEmpty()) {
            model.addAttribute("username", username);
            model.addAttribute("error", "Incorrect username or password. Please try again.");
            return "login";
        }

        // Rotate the session ID. The account contains only the ID, username and role.
        request.changeSessionId();
        request.getSession().setAttribute("account", account.get());
        return "redirect:/home";
    }

    @GetMapping("/register")
    public String showRegistration(HttpSession session) {
        return session.getAttribute("account") == null ? "register" : "redirect:/home";
    }

    @PostMapping("/register")
    public String register(@RequestParam(defaultValue = "") String username,
                           @RequestParam(defaultValue = "") String password,
                           @RequestParam(defaultValue = "") String confirmPassword,
                           HttpSession session, Model model, RedirectAttributes redirect) {
        if (session.getAttribute("account") != null) {
            return "redirect:/home";
        }
        try {
            // Public registration always creates a regular user.
            auth.registerUser(username, password, confirmPassword);
            redirect.addFlashAttribute("message", "Account created. Sign in to continue.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("username", username);
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
