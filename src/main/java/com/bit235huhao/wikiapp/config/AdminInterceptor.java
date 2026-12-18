package com.bit235huhao.wikiapp.config;

import com.bit235huhao.wikiapp.model.Account;
import com.bit235huhao.wikiapp.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

// Check existing sessions on all pages. Admin pages also require the admin role.
public class AdminInterceptor implements HandlerInterceptor {
    private final AuthService auth;
    private final boolean adminOnly;

    public AdminInterceptor(AuthService auth, boolean adminOnly) {
        this.auth = auth;
        this.adminOnly = adminOnly;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        Account account = session == null ? null : (Account) session.getAttribute("account");
        // A new account with the same name has a different ID.
        if (account != null && !auth.isCurrent(account)) {
            session.invalidate();
            account = null;
        }
        if (!adminOnly) {
            return true;
        }
        if (account == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (!account.admin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}
