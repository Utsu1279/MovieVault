package com.movievault.util;

import java.util.regex.Pattern;

/**
 * InputValidator - centralises the validation rules the coursework asks
 * for (full-name must not contain numbers, email must match a sensible
 * pattern, password minimum complexity, etc.).
 *
 * Keeping this in one place avoids duplicated regex scattered across
 * servlets and means the error messages stay consistent.
 */
public final class InputValidator {

    // RFC-5322-lite - fine for the coursework demo.
    private static final Pattern EMAIL =
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Letters, spaces, hyphens and apostrophes only.
    private static final Pattern NAME =
        Pattern.compile("^[A-Za-z][A-Za-z '\\-]{1,99}$");

    // >=8 chars, at least one letter, one digit, one special character.
    private static final Pattern STRONG_PASSWORD =
        Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$");

    private InputValidator() { /* utility class - no instances */ }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    public static boolean isValidName(String name) {
        return name != null && NAME.matcher(name.trim()).matches();
    }

    public static boolean isStrongPassword(String password) {
        return password != null && STRONG_PASSWORD.matcher(password).matches();
    }

    /**
     * Valid release year: anything from the birth of cinema to next
     * year (a few pre-release announcements slip in).
     */
    public static boolean isValidYear(int year) {
        int thisYear = java.time.Year.now().getValue();
        return year >= 1888 && year <= thisYear + 1;
    }

    /**
     * IMDb-style rating out of 10, with one decimal place.
     */
    public static boolean isValidRating(double rating) {
        return rating >= 0.0 && rating <= 10.0;
    }

    /**
     * Trim + HTML-escape a user-supplied string so it is safe to embed
     * in a JSP when <c:out> isn't being used. JSTL's default escaping
     * covers most cases, but for error messages returned via alert()
     * this is a belt-and-braces helper.
     */
    public static String sanitise(String v) {
        if (v == null) return "";
        return v.trim()
                .replace("&",  "&amp;")
                .replace("<",  "&lt;")
                .replace(">",  "&gt;")
                .replace("\"", "&quot;")
                .replace("'",  "&#39;");
    }
}
