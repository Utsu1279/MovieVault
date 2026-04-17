package com.movievault.controllers;

import com.movievault.model.Movie;
import com.movievault.service.MovieService;
import com.movievault.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * UpdateMovieServlet - /admin/update-movie
 *
 *  doGet  : load the current movie and render the pre-filled form
 *  doPost : validate + save changes
 */
@WebServlet("/admin/update-movie")
public class UpdateMovieServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final MovieService movieService = new MovieService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String idStr = req.getParameter("id");
        if (InputValidator.isBlank(idStr)) {
            res.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }
        try {
            Movie movie = movieService.findById(Integer.parseInt(idStr));
            if (movie == null) {
                req.getSession(true).setAttribute("flashMessage",
                    "That movie no longer exists.");
                res.sendRedirect(req.getContextPath() + "/admin/dashboard");
                return;
            }
            req.setAttribute("movie", movie);
            req.getRequestDispatcher("/WEB-INF/pages/update-movie.jsp")
               .forward(req, res);
        } catch (NumberFormatException | SQLException e) {
            e.printStackTrace();
            res.sendRedirect(req.getContextPath() + "/admin/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String idStr     = req.getParameter("id");
        String title     = req.getParameter("title");
        String genre     = req.getParameter("genre");
        String yearStr   = req.getParameter("releaseYear");
        String ratingStr = req.getParameter("rating");
        String desc      = req.getParameter("description");

        try {
            int id = Integer.parseInt(idStr);

            // Build the Movie up front so we can re-show it on errors.
            Movie m = new Movie();
            m.setId(id);
            m.setTitle(title);
            m.setGenre(genre);
            m.setDescription(desc == null ? "" : desc.trim());

            if (InputValidator.isBlank(title) || InputValidator.isBlank(genre)
                    || InputValidator.isBlank(yearStr) || InputValidator.isBlank(ratingStr)) {
                req.setAttribute("errorMessage", "All fields except description are required.");
                req.setAttribute("movie", m);
                req.getRequestDispatcher("/WEB-INF/pages/update-movie.jsp").forward(req, res);
                return;
            }

            int year = Integer.parseInt(yearStr.trim());
            BigDecimal rating = new BigDecimal(ratingStr.trim());

            if (!InputValidator.isValidYear(year)
                    || !InputValidator.isValidRating(rating.doubleValue())) {
                m.setReleaseYear(year);
                m.setRating(rating);
                req.setAttribute("errorMessage",
                    "Year must be 1888+ and rating between 0 and 10.");
                req.setAttribute("movie", m);
                req.getRequestDispatcher("/WEB-INF/pages/update-movie.jsp").forward(req, res);
                return;
            }

            m.setReleaseYear(year);
            m.setRating(rating);

            boolean ok = movieService.update(m);
            HttpSession s = req.getSession(true);
            s.setAttribute("flashMessage", ok
                ? "'" + m.getTitle() + "' updated."
                : "Movie could not be updated.");
            res.sendRedirect(req.getContextPath() + "/admin/dashboard");

        } catch (NumberFormatException nfe) {
            req.setAttribute("errorMessage", "Invalid number in year or rating field.");
            req.getRequestDispatcher("/WEB-INF/pages/update-movie.jsp").forward(req, res);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "Database error while saving.");
            req.getRequestDispatcher("/WEB-INF/pages/update-movie.jsp").forward(req, res);
        }
    }
}
