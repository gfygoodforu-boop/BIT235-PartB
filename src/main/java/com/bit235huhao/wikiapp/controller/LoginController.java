package com.bit235huhao.wikiapp.controller;

import com.bit235huhao.wikiapp.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String showLoginForm(HttpSession session) {
        return session.getAttribute("loggedInUser") == null ? "login" : "redirect:/admin";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam(defaultValue = "") String username,
                               @RequestParam(defaultValue = "") String password,
                               HttpServletRequest request, Model model) {
        if (!authService.authenticate(username, password)) {
            model.addAttribute("username", username);
            model.addAttribute("error", "Incorrect username or password. Please try again.");
            return "login";
        }

        // Keep the session data but give the signed-in browser a fresh session ID.
        request.changeSessionId();
        request.getSession().setAttribute("loggedInUser", username.strip());
        return "redirect:/admin";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
