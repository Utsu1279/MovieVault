package com.movievault.controllers;

import com.movievault.model.User;
import com.movievault.model.WatchlistEntry;
import com.movievault.service.WatchlistService;
import com.movievault.service.WatchlistService.Summary;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Queue;

/**
 * UserHomeServlet - /user/home
 *
 * Renders the member's personal watchlist with counts for total /
 * watching / completed / not-watched. The AuthFilter guarantees a
 * User is in session by the time this servlet runs.
 */
@WebServlet("/user/home")
public class UserHomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final WatchlistService watchlistService = new WatchlistService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        User me = (User) req.getSession().getAttribute("user");

        try {
            List<WatchlistEntry> list       = watchlistService.forUser(me.getId());
            Queue<WatchlistEntry> recentQ   = watchlistService.recentlyAdded(me.getId(), 5);
            Summary summary                 = watchlistService.summary(me.getId());

            req.setAttribute("entries",  list);
            req.setAttribute("recent",   recentQ);
            req.setAttribute("summary",  summary);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "Could not load your watchlist.");
        }
        req.getRequestDispatcher("/WEB-INF/pages/user-home.jsp").forward(req, res);
    }
}
