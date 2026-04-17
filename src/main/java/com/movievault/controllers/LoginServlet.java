package com.movievault.controllers;

import com.movievault.model.User;
import com.movievault.service.UserService;
import com.movievault.service.UserService.LoginOutcome;
import com.movievault.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * LoginServlet - /login
 *
 *  doGet  : render the login page
 *  doPost : validate credentials, handle lockout, role-based redirect
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // If already logged in, skip straight to the appropriate dash.
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("user") != null) {
            User u = (User) s.getAttribute("user");
            res.sendRedirect(req.getContextPath()
                + (u.isAdmin() ? "/admin/dashboard" : "/user/dashboard"));
            return;
        }
        req.getRequestDispatcher("/WEB-INF/pages/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        // ---- quick field-level validation ----
        if (InputValidator.isBlank(email) || InputValidator.isBlank(password)) {
            req.setAttribute("errorMessage", "Please enter both email and password.");
            req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/pages/login.jsp").forward(req, res);
            return;
        }

        // ---- delegate auth decision to the service layer ----
        LoginOutcome outcome = userService.attemptLogin(email, password);

        switch (outcome.result) {
            case OK:
                // Build a fresh session (prevents session-fixation attacks).
                HttpSession old = req.getSession(false);
                String redirect = old == null ? null
                    : (String) old.getAttribute("redirectAfterLogin");
                if (old != null) old.invalidate();

                HttpSession session = req.getSession(true);
                session.setAttribute("user", outcome.user);

                String ctx = req.getContextPath();
                if (redirect != null && !redirect.isBlank()) {
                    res.sendRedirect(ctx + redirect);
                } else {
                    res.sendRedirect(ctx +
                        (outcome.user.isAdmin() ? "/admin/dashboard"
                                                : "/user/dashboard"));
                }
                return;

            case LOCKED:
                req.setAttribute("errorMessage",
                    "This account is temporarily locked after too many failed "
                  + "login attempts. Please try again in "
                  + UserService.LOCKOUT_MINUTES + " minutes, or reset your password.");
                break;

            case BAD_CREDENTIALS:
                String msg = "Invalid email or password.";
                if (outcome.remainingAttempts > 0) {
                    msg += " " + outcome.remainingAttempts + " attempt"
                         + (outcome.remainingAttempts == 1 ? "" : "s")
                         + " remaining before lockout.";
                }
                req.setAttribute("errorMessage", msg);
                break;

            case ERROR:
            default:
                req.setAttribute("errorMessage",
                    "Something went wrong. Please try again in a moment.");
                break;
        }

        req.setAttribute("email", email);
        req.getRequestDispatcher("/WEB-INF/pages/login.jsp").forward(req, res);
    }
}
