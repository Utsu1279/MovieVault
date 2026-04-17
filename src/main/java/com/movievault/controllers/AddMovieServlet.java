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
 * AddMovieServlet - /admin/add-movie
 *
 *  doGet  : render the add-movie form
 *  doPost : validate & persist
 */
@WebServlet("/admin/add-movie")
public class AddMovieServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final MovieService movieService = new MovieService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/pages/add-movie.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String title       = req.getParameter("title");
        String genre       = req.getParameter("genre");
        String yearStr     = req.getParameter("releaseYear");
        String ratingStr   = req.getParameter("rating");
        String description = req.getParameter("description");

        // ---- validation ----
        if (InputValidator.isBlank(title) || InputValidator.isBlank(genre)
                || InputValidator.isBlank(yearStr) || InputValidator.isBlank(ratingStr)) {
            forward(req, res, "All fields except description are required.",
                    title, genre, yearStr, ratingStr, description);
            return;
        }

        int year;
        BigDecimal rating;
        try {
            year = Integer.parseInt(yearStr.trim());
            rating = new BigDecimal(ratingStr.trim());
        } catch (NumberFormatException nfe) {
            forward(req, res, "Year must be a whole number and rating a decimal.",
                    title, genre, yearStr, ratingStr, description);
            return;
        }

        if (!InputValidator.isValidYear(year)) {
            forward(req, res, "Please enter a realistic release year (1888 onwards).",
                    title, genre, yearStr, ratingStr, description);
            return;
        }
        if (!InputValidator.isValidRating(rating.doubleValue())) {
            forward(req, res, "Rating must be between 0.0 and 10.0.",
                    title, genre, yearStr, ratingStr, description);
            return;
        }

        try {
            Movie m = new Movie(title.trim(), genre.trim(), year, rating,
                                description == null ? "" : description.trim());
            movieService.add(m);
            req.getSession(true).setAttribute("flashMessage",
                "Movie '" + m.getTitle() + "' added to the catalogue.");
            res.sendRedirect(req.getContextPath() + "/admin/dashboard");
        } catch (SQLException e) {
            e.printStackTrace();
            forward(req, res, "Could not save the movie. Please try again.",
                    title, genre, yearStr, ratingStr, description);
        }
    }

    private void forward(HttpServletRequest req, HttpServletResponse res,
                         String err, String title, String genre, String year,
                         String rating, String description)
            throws ServletException, IOException {
        req.setAttribute("errorMessage", err);
        req.setAttribute("title", title);
        req.setAttribute("genre", genre);
        req.setAttribute("releaseYear", year);
        req.setAttribute("rating", rating);
        req.setAttribute("description", description);
        req.getRequestDispatcher("/WEB-INF/pages/add-movie.jsp").forward(req, res);
    }
}
