package com.movievault.controllers;

import com.movievault.service.ContactService;
import com.movievault.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * ContactServlet - /contact
 *
 *  doGet  : show the inquiry form
 *  doPost : validate + hand the message to ContactService
 */
@WebServlet("/contact")
public class ContactServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ContactService contactService = new ContactService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/pages/contact.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String name    = req.getParameter("name");
        String email   = req.getParameter("email");
        String subject = req.getParameter("subject");
        String message = req.getParameter("message");

        if (InputValidator.isBlank(name) || InputValidator.isBlank(subject)
                || InputValidator.isBlank(message)) {
            forward(req, res, "Please fill in name, subject and message.",
                    name, email, subject, message);
            return;
        }
        if (!InputValidator.isValidEmail(email)) {
            forward(req, res, "Please enter a valid email address.",
                    name, email, subject, message);
            return;
        }

        contactService.save(name, email, subject, message);
        req.setAttribute("successMessage",
            "Thanks for reaching out - we'll get back to you shortly.");
        req.getRequestDispatcher("/WEB-INF/pages/contact.jsp").forward(req, res);
    }

    private void forward(HttpServletRequest req, HttpServletResponse res,
                         String err, String name, String email,
                         String subject, String message)
            throws ServletException, IOException {
        req.setAttribute("errorMessage", err);
        req.setAttribute("name", name);
        req.setAttribute("email", email);
        req.setAttribute("subject", subject);
        req.setAttribute("message", message);
        req.getRequestDispatcher("/WEB-INF/pages/contact.jsp")
           .forward(req, res);
    }
}
