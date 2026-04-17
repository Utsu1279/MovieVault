<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"  %>
<% request.setAttribute("pageTitle", "My Watchlist"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="page-head">
    <h1>My Watchlist</h1>
    <a class="btn btn-secondary"
       href="${pageContext.request.contextPath}/user/dashboard">
        &larr; Browse more movies
    </a>
</div>

<div class="summary-grid">
    <div class="summary-tile accent">
        <div class="label">Total</div>
        <div class="value"><c:out value="${summary.total}"/></div>
    </div>
    <div class="summary-tile">
        <div class="label">Watching</div>
        <div class="value" style="color:var(--warn)">
            <c:out value="${summary.watching}"/>
        </div>
    </div>
    <div class="summary-tile">
        <div class="label">Completed</div>
        <div class="value" style="color:var(--success)">
            <c:out value="${summary.completed}"/>
        </div>
    </div>
    <div class="summary-tile">
        <div class="label">Not Watched</div>
        <div class="value"><c:out value="${summary.notWatched}"/></div>
    </div>
</div>

<h2>Movies</h2>

<c:choose>
    <c:when test="${empty entries}">
        <div class="alert alert-info">
            Your watchlist is empty.
            <a href="${pageContext.request.contextPath}/user/dashboard">
                Browse movies to add some.
            </a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="table-wrap">
            <table class="data">
                <thead>
                    <tr>
                        <th>Movie</th>
                        <th>Genre</th>
                        <th>Year</th>
                        <th>Rating</th>
                        <th>Status</th>
                        <th>Change status</th>
                        <th></th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="e" items="${entries}">
                        <tr>
                            <td><c:out value="${e.movieTitle}"/></td>
                            <td><c:out value="${e.movieGenre}"/></td>
                            <td><c:out value="${e.movieYear}"/></td>
                            <td><fmt:formatNumber value="${e.movieRating}" pattern="0.0"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${e.status == 'Watching'}">
                                        <span class="badge badge-watching">Watching</span>
                                    </c:when>
                                    <c:when test="${e.status == 'Completed'}">
                                        <span class="badge badge-completed">Completed</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-notwatched">Not Watched</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <form method="post"
                                      action="${pageContext.request.contextPath}/user/watchlist"
                                      style="display:flex; gap:0.4rem">
                                    <input type="hidden" name="action"   value="update-status"/>
                                    <input type="hidden" name="movieId"  value="${e.movieId}"/>
                                    <input type="hidden" name="redirect" value="/user/home"/>
                                    <select name="status" aria-label="Set status">
                                        <option value="Not Watched" ${e.status == 'Not Watched' ? 'selected' : ''}>Not Watched</option>
                                        <option value="Watching"    ${e.status == 'Watching'    ? 'selected' : ''}>Watching</option>
                                        <option value="Completed"   ${e.status == 'Completed'   ? 'selected' : ''}>Completed</option>
                                    </select>
                                    <button type="submit" class="btn btn-secondary btn-sm">Update</button>
                                </form>
                            </td>
                            <td>
                                <form method="post"
                                      action="${pageContext.request.contextPath}/user/watchlist"
                                      style="display:inline"
                                      onsubmit="return confirm('Remove &quot;${e.movieTitle}&quot; from your watchlist?');">
                                    <input type="hidden" name="action"   value="remove"/>
                                    <input type="hidden" name="movieId"  value="${e.movieId}"/>
                                    <input type="hidden" name="redirect" value="/user/home"/>
                                    <button type="submit" class="btn btn-danger btn-sm">Remove</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="_layout/footer.jsp"/>
