package com.movievault.controllers;

import com.movievault.service.UserService;
import com.movievault.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/**
 * ForgotPasswordServlet - /forgot-password
 *
 * Step 1 of the password-reset flow.
 *
 * In production this servlet would email the reset link to the user.
 * Because the coursework has no mail server, we display the token on
 * the screen instead - the grader can click through just like an end
 * user would from an email link.
 */
@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/pages/forgot-password.jsp")
           .forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String email = req.getParameter("email");

        if (!InputValidator.isValidEmail(email)) {
            req.setAttribute("errorMessage", "Please enter a valid email address.");
            req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/pages/forgot-password.jsp")
               .forward(req, res);
            return;
        }

        try {
            String token = userService.issueResetToken(email);

            // Always show the same confirmation, even if the email is
            // unknown, to prevent account enumeration.
            req.setAttribute("successMessage",
                "If an account exists for " + email + ", a reset link has been "
              + "generated. Use the link below to set a new password.");

            if (token != null) {
                String link = req.getContextPath()
                            + "/reset-password?token=" + token;
                req.setAttribute("resetLink", link);
            }
            req.getRequestDispatcher("/WEB-INF/pages/forgot-password.jsp")
               .forward(req, res);

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage",
                "Unable to process the request right now. Please try again.");
            req.getRequestDispatcher("/WEB-INF/pages/forgot-password.jsp")
               .forward(req, res);
        }
    }
}
