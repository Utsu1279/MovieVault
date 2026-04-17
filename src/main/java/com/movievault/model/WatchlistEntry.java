package com.movievault.model;

import java.sql.Timestamp;

/**
 * WatchlistEntry - represents a row of the `watchlist` join table plus
 * denormalised movie columns (title/genre/year/rating) so the user's
 * watch-history JSP can render everything in a single query.
 *
 * The status field mirrors the SQL ENUM exactly:
 *   "Not Watched" | "Watching" | "Completed"
 */
public class WatchlistEntry {

    private int       id;
    private int       userId;
    private int       movieId;
    private String    status;
    private Timestamp addedAt;
    private Timestamp updatedAt;

    // Joined movie fields (read-only from the user's point of view)
    private String  movieTitle;
    private String  movieGenre;
    private int     movieYear;
    private double  movieRating;

    public WatchlistEntry() { }

    // ---------- getters / setters ----------

    public int getId()                     { return id; }
    public void setId(int v)               { this.id = v; }

    public int getUserId()                 { return userId; }
    public void setUserId(int v)           { this.userId = v; }

    public int getMovieId()                { return movieId; }
    public void setMovieId(int v)          { this.movieId = v; }

    public String getStatus()              { return status; }
    public void setStatus(String v)        { this.status = v; }

    public Timestamp getAddedAt()          { return addedAt; }
    public void setAddedAt(Timestamp v)    { this.addedAt = v; }

    public Timestamp getUpdatedAt()        { return updatedAt; }
    public void setUpdatedAt(Timestamp v)  { this.updatedAt = v; }

    public String getMovieTitle()          { return movieTitle; }
    public void setMovieTitle(String v)    { this.movieTitle = v; }

    public String getMovieGenre()          { return movieGenre; }
    public void setMovieGenre(String v)    { this.movieGenre = v; }

    public int getMovieYear()              { return movieYear; }
    public void setMovieYear(int v)        { this.movieYear = v; }

    public double getMovieRating()         { return movieRating; }
    public void setMovieRating(double v)   { this.movieRating = v; }
}
