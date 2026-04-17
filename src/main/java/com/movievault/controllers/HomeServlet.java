package com.movievault.controllers;

import com.movievault.model.User;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * HomeServlet - /
 *
 * Root of the application. Routes based on auth state:
 *   not logged in  -> /login
 *   admin          -> /admin/dashboard
 *   user           -> /user/dashboard
 */
@WebServlet("")
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        HttpSession s = req.getSession(false);
        User user = (s == null) ? null : (User) s.getAttribute("user");

        String ctx = req.getContextPath();
        if (user == null) {
            res.sendRedirect(ctx + "/login");
        } else if (user.isAdmin()) {
            res.sendRedirect(ctx + "/admin/dashboard");
        } else {
            res.sendRedirect(ctx + "/user/dashboard");
        }
    }
}
