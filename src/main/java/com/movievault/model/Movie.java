package com.movievault.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Movie model - one row of the `movies` table.
 *
 * Rating is stored as BigDecimal so the SQL DECIMAL(3,1) precision is
 * preserved all the way to the JSP. A plain {@code double} would be
 * fine functionally, but BigDecimal makes the intent explicit.
 */
public class Movie {

    private int        id;
    private String     title;
    private String     genre;
    private int        releaseYear;
    private BigDecimal rating;
    private String     description;
    private Timestamp  createdAt;

    public Movie() { }

    public Movie(String title, String genre, int releaseYear,
                 BigDecimal rating, String description) {
        this.title       = title;
        this.genre       = genre;
        this.releaseYear = releaseYear;
        this.rating      = rating;
        this.description = description;
    }

    // ---------- getters / setters ----------

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public String getTitle()              { return title; }
    public void setTitle(String v)        { this.title = v; }

    public String getGenre()              { return genre; }
    public void setGenre(String v)        { this.genre = v; }

    public int getReleaseYear()           { return releaseYear; }
    public void setReleaseYear(int v)     { this.releaseYear = v; }

    public BigDecimal getRating()         { return rating; }
    public void setRating(BigDecimal v)   { this.rating = v; }

    public String getDescription()        { return description; }
    public void setDescription(String v)  { this.description = v; }

    public Timestamp getCreatedAt()       { return createdAt; }
    public void setCreatedAt(Timestamp v) { this.createdAt = v; }
}
