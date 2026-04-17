<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c"  uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"  %>
<% request.setAttribute("pageTitle", "Admin Dashboard"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="page-head">
    <h1>Admin Dashboard</h1>
    <div>
        <a class="btn btn-primary"
           href="${pageContext.request.contextPath}/admin/add-movie">
            + Add Movie
        </a>
    </div>
</div>

<div class="summary-grid">
    <div class="summary-tile accent">
        <div class="label">Total Movies</div>
        <div class="value"><c:out value="${movieCount}"/></div>
    </div>
    <div class="summary-tile">
        <div class="label">Undo Buffer</div>
        <div class="value"><c:out value="${undoStack.size()}"/></div>
    </div>
</div>

<div class="two-col">
    <div class="main">
        <h2>Available Movies</h2>

        <c:choose>
            <c:when test="${empty movies}">
                <div class="alert alert-info">
                    No movies yet. Click <em>Add Movie</em> to start.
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
                                <th>Actions</th>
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
                                    <td class="actions">
                                        <a class="btn btn-secondary btn-sm"
                                           href="${pageContext.request.contextPath}/admin/update-movie?id=${m.id}">
                                            Edit
                                        </a>
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/admin/delete-movie"
                                              style="display:inline"
                                              onsubmit="return confirm('Delete &quot;${m.title}&quot;?');">
                                            <input type="hidden" name="id" value="${m.id}"/>
                                            <button type="submit" class="btn btn-danger btn-sm">
                                                Delete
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
            <h3>Recently Deleted (Undo Stack)</h3>
            <c:choose>
                <c:when test="${empty undoStack}">
                    <p class="mini-list" style="color:var(--txt-3); font-size:0.9rem">
                        Nothing to undo yet.
                    </p>
                </c:when>
                <c:otherwise>
                    <ul class="mini-list">
                        <c:forEach var="deleted" items="${undoStack}" varStatus="status">
                            <li>
                                <span><c:out value="${deleted.title}"/></span>
                                <span class="hint">
                                    <c:out value="${deleted.releaseYear}"/>
                                </span>
                            </li>
                        </c:forEach>
                    </ul>
                    <form method="post" style="margin-top:1rem"
                          action="${pageContext.request.contextPath}/admin/undo-delete">
                        <button type="submit" class="btn btn-secondary btn-sm"
                                style="width:100%">
                            Undo Last Delete
                        </button>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </aside>
</div>

<jsp:include page="_layout/footer.jsp"/>
