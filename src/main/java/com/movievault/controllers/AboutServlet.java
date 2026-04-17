package com.movievault.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * AboutServlet - /about
 *
 * Static informational page. Implemented as a servlet rather than a
 * direct-access JSP because every view in MovieVault is reached
 * through the controller layer (MVC purity).
 */
@WebServlet("/about")
public class AboutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/pages/about.jsp").forward(req, res);
    }
}
