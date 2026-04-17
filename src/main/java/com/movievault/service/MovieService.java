package com.movievault.service;

import com.movievault.config.DBConfig;
import com.movievault.model.Movie;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * MovieService - CRUD + search/sort for the movies table.
 *
 * Demonstrates two of the data structures the module calls out:
 *
 *   * {@link ArrayList} - returned by all finder methods.
 *   * {@link Deque}     - used as a Stack to power "Undo Delete" in
 *                         the admin dashboard (last-in-first-out).
 *
 * The undo stack is stored per-session (the servlet passes its own
 * Deque in and out) so concurrent admins don't trample each other's
 * history.
 */
public class MovieService {

    // =================================================================
    // CREATE
    // =================================================================

    public int add(Movie m) throws SQLException {
        String sql = "INSERT INTO movies "
                   + "(title, genre, release_year, rating, description) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString    (1, m.getTitle());
            ps.setString    (2, m.getGenre());
            ps.setInt       (3, m.getReleaseYear());
            ps.setBigDecimal(4, m.getRating());
            ps.setString    (5, m.getDescription());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    m.setId(newId);
                    return newId;
                }
            }
        }
        return -1;
    }

    // =================================================================
    // READ
    // =================================================================

    /** Every movie in the catalogue, newest first. */
    public List<Movie> findAll() throws SQLException {
        String sql = "SELECT * FROM movies ORDER BY created_at DESC, id DESC";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Movie> out = new ArrayList<>();
            while (rs.next()) out.add(mapRow(rs));
            return out;
        }
    }

    public Movie findById(int id) throws SQLException {
        String sql = "SELECT * FROM movies WHERE id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * Search + sort in one round-trip.
     *
     * @param keyword    optional - matches title or genre (LIKE %kw%)
     * @param sortColumn one of id / title / release_year / rating.
     *                   Sanitised via a whitelist to prevent SQL
     *                   injection through the ORDER BY clause.
     */
    public List<Movie> search(String keyword, String sortColumn) throws SQLException {

        // Whitelist ORDER BY to stop SQL injection - can't parameterise
        // column identifiers in JDBC.
        String safeSort;
        switch (sortColumn == null ? "id" : sortColumn.toLowerCase()) {
            case "title":        safeSort = "title ASC";        break;
            case "release_year": safeSort = "release_year DESC"; break;
            case "rating":       safeSort = "rating DESC";       break;
            case "id":
            default:             safeSort = "id ASC";            break;
        }

        String sql = "SELECT * FROM movies "
                   + "WHERE (? = '' OR title LIKE ? OR genre LIKE ?) "
                   + "ORDER BY " + safeSort;

        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            String kw = keyword == null ? "" : keyword.trim();
            ps.setString(1, kw);
            ps.setString(2, "%" + kw + "%");
            ps.setString(3, "%" + kw + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Movie> out = new ArrayList<>();
                while (rs.next()) out.add(mapRow(rs));
                return out;
            }
        }
    }

    /** Top N newest movies - powers the "Recently Added" sidebar. */
    public List<Movie> findRecent(int limit) throws SQLException {
        String sql = "SELECT * FROM movies ORDER BY created_at DESC, id DESC LIMIT ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<Movie> out = new ArrayList<>();
                while (rs.next()) out.add(mapRow(rs));
                return out;
            }
        }
    }

    // =================================================================
    // UPDATE
    // =================================================================

    public boolean update(Movie m) throws SQLException {
        String sql = "UPDATE movies SET title = ?, genre = ?, "
                   + "release_year = ?, rating = ?, description = ? "
                   + "WHERE id = ?";
        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString    (1, m.getTitle());
            ps.setString    (2, m.getGenre());
            ps.setInt       (3, m.getReleaseYear());
            ps.setBigDecimal(4, m.getRating());
            ps.setString    (5, m.getDescription());
            ps.setInt       (6, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // =================================================================
    // DELETE + UNDO (Stack)
    // =================================================================

    /**
     * Delete a movie and push the snapshot on to the supplied undo
     * stack so the admin can revert the operation.
     *
     * The stack is passed in (rather than kept as an instance field)
     * so multiple admins can each have their own undo history held in
     * their HTTP session.
     */
    public boolean deleteWithUndo(int id, Deque<Movie> undoStack) throws SQLException {
        Movie snapshot = findById(id);
        if (snapshot == null) return false;

        try (Connection c = DBConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM movies WHERE id = ?")) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                undoStack.push(snapshot);       // LIFO - Stack behaviour
                return true;
            }
        }
        return false;
    }

    /**
     * Pop the top of the stack and re-insert it. Returns the restored
     * movie (with a fresh id) or null if the stack was empty.
     */
    public Movie undoLastDelete(Deque<Movie> undoStack) throws SQLException {
        if (undoStack == null || undoStack.isEmpty()) return null;
        Movie m = undoStack.pop();
        int newId = add(m);
        return newId > 0 ? m : null;
    }

    // =================================================================
    // ROW MAPPER
    // =================================================================

    private Movie mapRow(ResultSet rs) throws SQLException {
        Movie m = new Movie();
        m.setId         (rs.getInt       ("id"));
        m.setTitle      (rs.getString    ("title"));
        m.setGenre      (rs.getString    ("genre"));
        m.setReleaseYear(rs.getInt       ("release_year"));
        m.setRating     (rs.getBigDecimal("rating"));
        m.setDescription(rs.getString    ("description"));
        m.setCreatedAt  (rs.getTimestamp ("created_at"));
        return m;
    }

    // Convenience factory so controllers can parse form fields with a
    // single call instead of 5 setters scattered around.
    public static Movie fromForm(String title, String genre,
                                 String year, String rating,
                                 String description) {
        Movie m = new Movie();
        m.setTitle      (title       == null ? "" : title.trim());
        m.setGenre      (genre       == null ? "" : genre.trim());
        m.setReleaseYear(Integer.parseInt(year.trim()));
        m.setRating     (new BigDecimal(rating.trim()));
        m.setDescription(description == null ? "" : description.trim());
        return m;
    }
}
