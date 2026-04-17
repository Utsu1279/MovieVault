package com.movievault.service;

import com.movievault.config.DBConfig;
import com.movievault.model.WatchlistEntry;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * WatchlistService - per-user watch history: add / update status / list
 * / summary counts.
 *
 * Demonstrates the {@link Queue} data structure (FIFO) via
 * {@link #recentlyAdded(int, int)} which enqueues recent additions and
 * returns them in insertion order. Together with the Stack in
 * MovieService and the ArrayList used throughout, this covers the
 * "utilise data structures" objective from the brief.
 */
public class WatchlistService {

    // =================================================================
    // ADD / UPDATE
    // =================================================================

    /**
     * Insert a movie into the user's watchlist. Uses ON DUPLICATE KEY
     * UPDATE so clicking 'Add to Watchlist' twice is a no-op rather
     * than an error.
     */
    public void addToWatchlist(int userId, int movieId) throws SQLException {
        String sql = "INSERT INTO watchlist (user_id, movie_id, status) "
                   + "VALUES (?, ?, 'Not Watched') "
                   + "ON DUPLICATE KEY UPDATE status = status";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, movieId);
            ps.executeUpdate();
        }
    }

    /**
     * Update the status field for a watchlist entry. Only accepts the
     * three values declared on the MySQL ENUM.
     */
    public boolean updateStatus(int userId, int movieId, String status)
            throws SQLException {
        if (!isValidStatus(status)) return false;

        String sql = "UPDATE watchlist SET status = ? "
                   + "WHERE user_id = ? AND movie_id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt   (2, userId);
            ps.setInt   (3, movieId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Remove a movie from the user's watchlist. */
    public boolean remove(int userId, int movieId) throws SQLException {
        String sql = "DELETE FROM watchlist WHERE user_id = ? AND movie_id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, movieId);
            return ps.executeUpdate() > 0;
        }
    }

    // =================================================================
    // READ
    // =================================================================

    /** All of the user's watchlist entries, newest first. */
    public List<WatchlistEntry> forUser(int userId) throws SQLException {
        String sql =
            "SELECT w.id, w.user_id, w.movie_id, w.status, "
          + "       w.added_at, w.updated_at, "
          + "       m.title, m.genre, m.release_year, m.rating "
          + "FROM watchlist w "
          + "JOIN movies m ON m.id = w.movie_id "
          + "WHERE w.user_id = ? "
          + "ORDER BY w.added_at DESC";

        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<WatchlistEntry> out = new ArrayList<>();
                while (rs.next()) out.add(mapRow(rs));
                return out;
            }
        }
    }

    /**
     * Most-recently-added entries rendered as a FIFO Queue, which keeps
     * the insertion order visible at the JSP level. The iteration order
     * of LinkedList-backed Queue is stable.
     */
    public Queue<WatchlistEntry> recentlyAdded(int userId, int limit) throws SQLException {
        String sql =
            "SELECT w.id, w.user_id, w.movie_id, w.status, "
          + "       w.added_at, w.updated_at, "
          + "       m.title, m.genre, m.release_year, m.rating "
          + "FROM watchlist w "
          + "JOIN movies m ON m.id = w.movie_id "
          + "WHERE w.user_id = ? "
          + "ORDER BY w.added_at DESC "
          + "LIMIT ?";

        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                Queue<WatchlistEntry> q = new LinkedList<>();
                while (rs.next()) q.offer(mapRow(rs));   // enqueue
                return q;
            }
        }
    }

    // =================================================================
    // SUMMARY (counts for the User Home hero strip)
    // =================================================================

    public static class Summary {
        public int total;
        public int watching;
        public int completed;
        public int notWatched;

        // JavaBean getters - required so JSP EL (e.g. ${summary.total})
        // can resolve the properties. Without these, Jakarta EL throws
        // PropertyNotFoundException and user-home.jsp fails with 500.
        public int getTotal()      { return total; }
        public int getWatching()   { return watching; }
        public int getCompleted()  { return completed; }
        public int getNotWatched() { return notWatched; }
    }

    public Summary summary(int userId) throws SQLException {
        String sql = "SELECT status, COUNT(*) AS n "
                   + "FROM watchlist WHERE user_id = ? GROUP BY status";
        Summary s = new Summary();
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString("status");
                    int n = rs.getInt("n");
                    s.total += n;
                    switch (st) {
                        case "Watching":    s.watching   = n; break;
                        case "Completed":   s.completed  = n; break;
                        case "Not Watched": s.notWatched = n; break;
                    }
                }
            }
        }
        return s;
    }

    // =================================================================
    // helpers
    // =================================================================

    private boolean isValidStatus(String s) {
        return "Not Watched".equals(s)
            || "Watching".equals(s)
            || "Completed".equals(s);
    }

    private WatchlistEntry mapRow(ResultSet rs) throws SQLException {
        WatchlistEntry e = new WatchlistEntry();
        e.setId         (rs.getInt      ("id"));
        e.setUserId     (rs.getInt      ("user_id"));
        e.setMovieId    (rs.getInt      ("movie_id"));
        e.setStatus     (rs.getString   ("status"));
        e.setAddedAt    (rs.getTimestamp("added_at"));
        e.setUpdatedAt  (rs.getTimestamp("updated_at"));
        e.setMovieTitle (rs.getString   ("title"));
        e.setMovieGenre (rs.getString   ("genre"));
        e.setMovieYear  (rs.getInt      ("release_year"));
        e.setMovieRating(rs.getDouble   ("rating"));
        return e;
    }
}
