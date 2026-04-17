package com.movievault.controllers;

import com.movievault.model.Movie;
import com.movievault.service.MovieService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Deque;

/**
 * UndoDeleteServlet - /admin/undo-delete
 *
 * Pops the most recently deleted movie off the admin's undo stack and
 * re-inserts it into the database. The Stack data structure is what
 * gives this its LIFO behaviour.
 */
@WebServlet("/admin/undo-delete")
public class UndoDeleteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final MovieService movieService = new MovieService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        HttpSession s = req.getSession(true);
        try {
            Deque<Movie> stack = AdminDashboardServlet.fetchUndoStack(req);
            Movie restored = movieService.undoLastDelete(stack);
            s.setAttribute("flashMessage", restored != null
                ? "Restored '" + restored.getTitle() + "' to the catalogue."
                : "Nothing to undo.");
        } catch (SQLException e) {
            e.printStackTrace();
            s.setAttribute("flashMessage", "Could not restore the movie.");
        }
        res.sendRedirect(req.getContextPath() + "/admin/dashboard");
    }
}
