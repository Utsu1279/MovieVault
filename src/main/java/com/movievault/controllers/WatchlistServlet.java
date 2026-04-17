package com.movievault.controllers;

import com.movievault.model.User;
import com.movievault.service.WatchlistService;
import com.movievault.util.InputValidator;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/**
 * WatchlistServlet - /user/watchlist
 *
 * Handles all mutations to the current user's watchlist via an action
 * parameter:
 *
 *   action=add            -> add the given movieId
 *   action=remove         -> remove the given movieId
 *   action=update-status  -> change the watch status
 *
 * Each action redirects back to /user/home so the refreshed counts and
 * entries show up immediately.
 */
@WebServlet("/user/watchlist")
public class WatchlistServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final WatchlistService watchlistService = new WatchlistService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        User me = (User) req.getSession().getAttribute("user");
        HttpSession s = req.getSession(true);

        String action = req.getParameter("action");
        String movieId = req.getParameter("movieId");
        String status  = req.getParameter("status");
        String redirect = req.getParameter("redirect");  // where to go back to

        try {
            int mid = Integer.parseInt(movieId);
            switch (action == null ? "" : action) {

                case "add":
                    watchlistService.addToWatchlist(me.getId(), mid);
                    s.setAttribute("flashMessage", "Added to your watchlist.");
                    break;

                case "remove":
                    watchlistService.remove(me.getId(), mid);
                    s.setAttribute("flashMessage", "Removed from your watchlist.");
                    break;

                case "update-status":
                    boolean ok = watchlistService.updateStatus(me.getId(), mid, status);
                    s.setAttribute("flashMessage", ok
                        ? "Watch status updated."
                        : "Invalid watch status.");
                    break;

                default:
                    s.setAttribute("flashMessage", "Unknown watchlist action.");
            }
        } catch (NumberFormatException nfe) {
            s.setAttribute("flashMessage", "Invalid movie id.");
        } catch (SQLException e) {
            e.printStackTrace();
            s.setAttribute("flashMessage", "Database error - please try again.");
        }

        // Default to user home if the caller didn't request a specific target.
        String dest = InputValidator.isBlank(redirect) ? "/user/home" : redirect;
        res.sendRedirect(req.getContextPath() + dest);
    }
}
