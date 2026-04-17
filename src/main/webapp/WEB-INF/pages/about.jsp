<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<% request.setAttribute("pageTitle", "About"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="page-head">
    <h1>About MovieVault</h1>
</div>

<div class="card" style="max-width:820px">
    <h2>What it is</h2>
    <p>
        MovieVault is a web-based movie catalogue and personal watchlist
        manager. Administrators maintain the catalogue - adding,
        updating and deleting movies - while members browse the
        collection, add titles to their watchlist, and track their
        progress with three status levels: Not Watched, Watching, and
        Completed.
    </p>

    <h2 style="margin-top:1.8rem">Why it exists</h2>
    <p>
        Keeping track of what you've watched across streaming services,
        lists of recommendations and notes-app jotters quickly becomes
        unmanageable. MovieVault brings everything into a single
        dashboard with real-time search and sort, so the movie you
        meant to watch last week isn't lost in a spreadsheet.
    </p>

    <h2 style="margin-top:1.8rem">Who it is for</h2>
    <ul>
        <li>Movie enthusiasts who want a structured watchlist</li>
        <li>Students and casual streamers tracking progress</li>
        <li>Content creators keeping a reviewable archive</li>
    </ul>

    <h2 style="margin-top:1.8rem">Technology</h2>
    <p>
        Built as a Java EE Dynamic Web Project: Servlets + JSP for the
        controller and view layers, a plain POJO model, MySQL for
        persistence, and a lightweight CSS theme with flexbox + grid
        for responsiveness (no frameworks). The implementation follows
        the MVC architectural pattern with additional utility and
        service packages for maintainability.
    </p>

    <h2 style="margin-top:1.8rem">Credits</h2>
    <p>
        Developed by <strong>Utsarga Chaulagain</strong> (24046662) for
        the CS5003NI Data Structures and Specialist Programming module
        at Islington College, London Metropolitan University.
    </p>
</div>

<jsp:include page="_layout/footer.jsp"/>
