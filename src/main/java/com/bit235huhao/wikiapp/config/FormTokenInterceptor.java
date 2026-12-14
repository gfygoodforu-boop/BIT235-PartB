package com.bit235huhao.wikiapp.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.UUID;
import org.springframework.web.servlet.HandlerInterceptor;

// A hidden field ties each POST (including login and logout) to its browser session.
public class FormTokenInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession();
        String token = (String) session.getAttribute("csrfToken");
        if ("POST".equals(request.getMethod())) {
            if (token == null || !token.equals(request.getParameter("_csrf"))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
        } else if (token == null) {
            session.setAttribute("csrfToken", UUID.randomUUID().toString());
        }
        return true;
    }
}
