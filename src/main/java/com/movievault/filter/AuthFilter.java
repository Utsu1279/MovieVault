package com.movievault.filter;

import com.movievault.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

/**
 * AuthFilter - enforces the coursework's "redirect management" rule.
 *
 * Every request into /admin/* must belong to a logged-in user whose
 * role == "admin"; everything under /user/* needs any authenticated
 * user. Unauthenticated visitors get bounced back to /login, while
 * non-admin users who wander into /admin/* get an error page.
 *
 * Public paths (login, register, about, contact, static assets, etc.)
 * are allowed through untouched so the home page is reachable.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = "/*")
public class AuthFilter implements Filter {

    /** Paths that never require authentication. */
    private static final Set<String> PUBLIC_PREFIXES = Set.of(
        "/login", "/register", "/logout",
        "/forgot-password", "/reset-password",
        "/about", "/contact",
        "/css/", "/js/", "/images/",
        "/favicon.ico"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;

        String ctx  = request.getContextPath();
        String uri  = request.getRequestURI();
        String path = uri.substring(ctx.length());
        if (path.isEmpty()) path = "/";

        // ---------- public paths (incl. static assets) ----------
        if (isPublic(path)) {
            chain.doFilter(req, res);
            return;
        }

        // ---------- session check ----------
        HttpSession session = request.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");

        if (user == null) {
            // Not logged in - redirect to login, remembering what they
            // were trying to reach so we can return there after auth.
            session = request.getSession(true);
            session.setAttribute("redirectAfterLogin", path);
            response.sendRedirect(ctx + "/login");
            return;
        }

        // ---------- role guard for /admin/* ----------
        if (path.startsWith("/admin") && !user.isAdmin()) {
            request.setAttribute("errorMessage",
                "You need administrator privileges to access that page.");
            request.getRequestDispatcher("/WEB-INF/pages/403.jsp")
                   .forward(request, response);
            return;
        }

        // Default: allow through
        chain.doFilter(req, res);
    }

    // ---------- helpers ----------

    private boolean isPublic(String path) {
        // Root "/" counts as public - lets the landing page be chosen
        // by web.xml's welcome-file-list.
        if ("/".equals(path)) return true;
        for (String prefix : PUBLIC_PREFIXES) {
            if (path.equals(prefix) || path.startsWith(prefix)) return true;
        }
        return false;
    }
}
