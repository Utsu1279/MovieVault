<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"  %>
<% request.setAttribute("pageTitle", "Browse Movies"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="page-head">
    <h1>Browse Movies</h1>
    <a class="btn btn-secondary"
       href="${pageContext.request.contextPath}/user/home">
        My Watchlist &rarr;
    </a>
</div>

<div class="toolbar">
    <form method="get"
          action="${pageContext.request.contextPath}/user/dashboard"
          class="form">
        <input type="search" name="search"
               value="<c:out value='${searchKeyword}'/>"
               placeholder="Search title or genre..."
               style="min-width:240px"/>
        <select name="sort" aria-label="Sort by">
            <option value="id"           ${sortColumn == 'id'           ? 'selected' : ''}>Sort: ID</option>
            <option value="title"        ${sortColumn == 'title'        ? 'selected' : ''}>Sort: Title (A-Z)</option>
            <option value="release_year" ${sortColumn == 'release_year' ? 'selected' : ''}>Sort: Year (newest)</option>
            <option value="rating"       ${sortColumn == 'rating'       ? 'selected' : ''}>Sort: Rating (high-low)</option>
        </select>
        <button type="submit" class="btn btn-primary btn-sm">Apply</button>
        <a class="btn btn-ghost btn-sm"
           href="${pageContext.request.contextPath}/user/dashboard">Reset</a>
    </form>
</div>

<div class="two-col">
    <div class="main">
        <c:choose>
            <c:when test="${empty movies}">
                <div class="alert alert-info">
                    No movies match your filters. Try another keyword.
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Title</th>
                                <th>Genre</th>
                                <th>Year</th>
                                <th>Rating</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="m" items="${movies}">
                                <tr>
                                    <td><c:out value="${m.id}"/></td>
                                    <td><c:out value="${m.title}"/></td>
                                    <td><c:out value="${m.genre}"/></td>
                                    <td><c:out value="${m.releaseYear}"/></td>
                                    <td><fmt:formatNumber value="${m.rating}" pattern="0.0"/></td>
                                    <td>
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/user/watchlist"
                                              style="display:inline">
                                            <input type="hidden" name="action"   value="add"/>
                                            <input type="hidden" name="movieId"  value="${m.id}"/>
                                            <input type="hidden" name="redirect" value="/user/dashboard"/>
                                            <button type="submit" class="btn btn-primary btn-sm">
                                                + Watchlist
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <aside class="side">
        <div class="card" style="padding:1.2rem">
            <h3>Recently Added</h3>
            <c:choose>
                <c:when test="${empty recentMovies}">
                    <p style="color:var(--txt-3); font-size:0.9rem">
                        No movies yet.
                    </p>
                </c:when>
                <c:otherwise>
                    <ul class="mini-list">
                        <c:forEach var="rm" items="${recentMovies}">
                            <li>
                                <span><c:out value="${rm.title}"/></span>
                                <span class="hint">
                                    <c:out value="${rm.releaseYear}"/>
                                </span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </div>
    </aside>
</div>

<jsp:include page="_layout/footer.jsp"/>
