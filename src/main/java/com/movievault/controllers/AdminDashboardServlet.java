package com.movievault.controllers;

import com.movievault.model.Movie;
import com.movievault.service.MovieService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * AdminDashboardServlet - /admin/dashboard
 *
 * Lists every movie plus the admin's per-session "recently deleted"
 * stack so they can undo the most recent removal.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final MovieService movieService = new MovieService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        try {
            List<Movie> movies = movieService.findAll();
            req.setAttribute("movies", movies);
            req.setAttribute("movieCount", movies.size());

            // Pull (or initialise) the undo stack from the admin session.
            Deque<Movie> undo = fetchUndoStack(req);
            req.setAttribute("undoStack", undo);

        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage",
                "Could not load movies from the database.");
        }
        req.getRequestDispatcher("/WEB-INF/pages/admin-dashboard.jsp")
           .forward(req, res);
    }

    /** Shared helper - creates the stack lazily the first time it's needed. */
    @SuppressWarnings("unchecked")
    static Deque<Movie> fetchUndoStack(HttpServletRequest req) {
        HttpSession s = req.getSession(true);
        Deque<Movie> stack = (Deque<Movie>) s.getAttribute("undoStack");
        if (stack == null) {
            stack = new ArrayDeque<>();
            s.setAttribute("undoStack", stack);
        }
        return stack;
    }
}
