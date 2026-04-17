package com.movievault.controllers;

import com.movievault.service.UserService;
import com.movievault.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/**
 * RegisterServlet - /register
 *
 *  doGet  : render the registration page
 *  doPost : validate input, enforce unique email, create the account,
 *           redirect to login.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/pages/register.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String fullName = req.getParameter("fullName");
        String email    = req.getParameter("email");
        String password = req.getParameter("password");
        String confirm  = req.getParameter("confirmPassword");

        // ---- field-level validation ----
        if (!InputValidator.isValidName(fullName)) {
            forwardWithError(req, res,
                "Full name must contain letters only (no numbers or symbols).",
                fullName, email);
            return;
        }
        if (!InputValidator.isValidEmail(email)) {
            forwardWithError(req, res,
                "Please enter a valid email address.", fullName, email);
            return;
        }
        if (!InputValidator.isStrongPassword(password)) {
            forwardWithError(req, res,
                "Password must be at least 8 characters and include a letter, "
              + "a digit, and a special character.", fullName, email);
            return;
        }
        if (!password.equals(confirm)) {
            forwardWithError(req, res,
                "Passwords do not match.", fullName, email);
            return;
        }

        try {
            // ---- uniqueness check (coursework requires one) ----
            if (userService.emailExists(email)) {
                forwardWithError(req, res,
                    "An account with that email address already exists.",
                    fullName, email);
                return;
            }

            userService.register(fullName, email, password);

            // Stash a success banner in the flash scope so the login
            // page can welcome them.
            req.getSession(true).setAttribute("flashMessage",
                "Account created successfully. Please log in.");
            res.sendRedirect(req.getContextPath() + "/login");

        } catch (SQLException e) {
            e.printStackTrace();
            forwardWithError(req, res,
                "Something went wrong while creating your account. "
              + "Please try again.", fullName, email);
        }
    }

    // ---------- helpers ----------

    private void forwardWithError(HttpServletRequest req, HttpServletResponse res,
                                  String msg, String fullName, String email)
            throws ServletException, IOException {
        req.setAttribute("errorMessage", msg);
        req.setAttribute("fullName", fullName);
        req.setAttribute("email",    email);
        req.getRequestDispatcher("/WEB-INF/pages/register.jsp").forward(req, res);
    }
}
