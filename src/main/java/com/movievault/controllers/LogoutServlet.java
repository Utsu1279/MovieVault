package com.movievault.controllers;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * LogoutServlet - /logout
 *
 * Invalidates the current session and sends the user back to the login
 * page with a short success banner.
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();

        // Fresh session just for the flash message.
        req.getSession(true).setAttribute("flashMessage",
            "You have been logged out. See you again soon.");
        res.sendRedirect(req.getContextPath() + "/login");
    }
}
