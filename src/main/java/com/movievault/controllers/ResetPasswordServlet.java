package com.movievault.controllers;

import com.movievault.service.UserService;
import com.movievault.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/**
 * ResetPasswordServlet - /reset-password
 *
 * Step 2 of the password reset flow. The token is carried in the query
 * string (?token=...), typed back in a hidden field on POST.
 */
@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String token = req.getParameter("token");
        if (InputValidator.isBlank(token)) {
            req.setAttribute("errorMessage",
                "Missing reset token. Please start the password-reset process again.");
        }
        req.setAttribute("token", token);
        req.getRequestDispatcher("/WEB-INF/pages/reset-password.jsp")
           .forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String token    = req.getParameter("token");
        String password = req.getParameter("password");
        String confirm  = req.getParameter("confirmPassword");

        if (InputValidator.isBlank(token)) {
            forward(req, res, "Missing reset token.", token);
            return;
        }
        if (!InputValidator.isStrongPassword(password)) {
            forward(req, res,
                "Password must be at least 8 characters with a letter, digit, and special character.",
                token);
            return;
        }
        if (!password.equals(confirm)) {
            forward(req, res, "Passwords do not match.", token);
            return;
        }

        try {
            boolean ok = userService.resetPassword(token, password);
            if (!ok) {
                forward(req, res,
                    "This reset link is invalid or has expired. Please request a new one.",
                    token);
                return;
            }
            req.getSession(true).setAttribute("flashMessage",
                "Your password has been reset. Please log in with your new password.");
            res.sendRedirect(req.getContextPath() + "/login");

        } catch (SQLException e) {
            e.printStackTrace();
            forward(req, res, "Something went wrong. Please try again.", token);
        }
    }

    private void forward(HttpServletRequest req, HttpServletResponse res,
                         String err, String token)
            throws ServletException, IOException {
        req.setAttribute("errorMessage", err);
        req.setAttribute("token", token);
        req.getRequestDispatcher("/WEB-INF/pages/reset-password.jsp")
           .forward(req, res);
    }
}
