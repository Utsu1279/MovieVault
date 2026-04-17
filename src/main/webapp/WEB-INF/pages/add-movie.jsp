<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<% request.setAttribute("pageTitle", "Add Movie"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="page-head">
    <h1>Add a New Movie</h1>
    <a class="btn btn-ghost"
       href="${pageContext.request.contextPath}/admin/dashboard">
        &larr; Back to Dashboard
    </a>
</div>

<div class="card" style="max-width:720px">
    <form method="post"
          action="${pageContext.request.contextPath}/admin/add-movie"
          novalidate>

        <div class="form-group">
            <label for="title">Title</label>
            <input type="text" id="title" name="title" required
                   value="<c:out value='${title}'/>"
                   placeholder="Movie title" autofocus/>
        </div>

        <div class="form-row">
            <div class="form-group">
                <label for="genre">Genre</label>
                <input type="text" id="genre" name="genre" required
                       value="<c:out value='${genre}'/>"
                       placeholder="Sci-Fi / Thriller / ..."/>
            </div>
            <div class="form-group">
                <label for="releaseYear">Release Year</label>
                <input type="number" id="releaseYear" name="releaseYear" required
                       min="1888" max="2100"
                       value="<c:out value='${releaseYear}'/>"/>
            </div>
            <div class="form-group">
                <label for="rating">Rating (0 - 10)</label>
                <input type="number" id="rating" name="rating" required
                       step="0.1" min="0" max="10"
                       value="<c:out value='${rating}'/>"/>
            </div>
        </div>

        <div class="form-group">
            <label for="description">Description</label>
            <textarea id="description" name="description"
                      placeholder="Short plot summary (optional)"><c:out value="${description}"/></textarea>
        </div>

        <div class="form-actions">
            <button type="submit" class="btn btn-primary">Save Movie</button>
            <a class="btn btn-ghost"
               href="${pageContext.request.contextPath}/admin/dashboard">Cancel</a>
        </div>
    </form>
</div>

<jsp:include page="_layout/footer.jsp"/>
