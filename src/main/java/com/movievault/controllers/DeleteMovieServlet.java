package com.movievault.controllers;

import com.movievault.model.Movie;
import com.movievault.service.MovieService;
import com.movievault.util.InputValidator;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Deque;

/**
 * DeleteMovieServlet - /admin/delete-movie
 *
 * Removes a movie from the catalogue and pushes a snapshot onto the
 * admin's per-session undo stack (see MovieService#deleteWithUndo).
 */
@WebServlet("/admin/delete-movie")
public class DeleteMovieServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final MovieService movieService = new MovieService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        String idStr = req.getParameter("id");
        HttpSession s = req.getSession(true);

        if (InputValidator.isBlank(idStr)) {
            s.setAttribute("flashMessage", "No movie selected to delete.");
            res.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            Deque<Movie> stack = AdminDashboardServlet.fetchUndoStack(req);
            boolean ok = movieService.deleteWithUndo(id, stack);
            s.setAttribute("flashMessage", ok
                ? "Movie deleted. You can undo this from the Recently Deleted panel."
                : "Could not delete the selected movie.");
        } catch (NumberFormatException nfe) {
            s.setAttribute("flashMessage", "Invalid movie id.");
        } catch (SQLException e) {
            e.printStackTrace();
            s.setAttribute("flashMessage", "Database error while deleting.");
        }
        res.sendRedirect(req.getContextPath() + "/admin/dashboard");
    }
}
