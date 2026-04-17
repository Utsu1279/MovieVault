package com.movievault.controllers;

import com.movievault.model.Movie;
import com.movievault.service.MovieService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * UserDashboardServlet - /user/dashboard
 *
 * Browse-movies page for members. Supports a search keyword and a sort
 * column, driven by the "search" and "sort" query parameters. The
 * sidebar shows the "Recently added" queue taken from MovieService.
 */
@WebServlet("/user/dashboard")
public class UserDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final MovieService movieService = new MovieService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String keyword = req.getParameter("search");
        String sort    = req.getParameter("sort");

        try {
            List<Movie> movies = movieService.search(keyword, sort);
            List<Movie> recent = movieService.findRecent(5);
            req.setAttribute("movies", movies);
            req.setAttribute("recentMovies", recent);
            req.setAttribute("searchKeyword", keyword);
            req.setAttribute("sortColumn",    sort);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "Could not load movies.");
        }
        req.getRequestDispatcher("/WEB-INF/pages/user-dashboard.jsp").forward(req, res);
    }
}
