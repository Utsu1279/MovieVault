<%--
  Shared page header - produced by every JSP through <jsp:include>.
  Expects (optional) request attributes:
    pageTitle  : <title> text
    activeNav  : id of the nav link to highlight (not currently used)
--%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // Page title fall-through
    String pageTitle = (String) request.getAttribute("pageTitle");
    if (pageTitle == null || pageTitle.isEmpty()) pageTitle = "MovieVault";
    request.setAttribute("pageTitle", pageTitle);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle}"/> - MovieVault</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/theme.css">
</head>
<body>

<header class="site-header">
    <a class="brand" href="${pageContext.request.contextPath}/">MOVIEVAULT</a>
    <nav class="nav">
        <c:choose>
            <c:when test="${not empty sessionScope.user}">
                <c:choose>
                    <c:when test="${sessionScope.user.admin}">
                        <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
                        <a href="${pageContext.request.contextPath}/admin/add-movie">Add Movie</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/user/dashboard">Browse</a>
                        <a href="${pageContext.request.contextPath}/user/home">My Watchlist</a>
                    </c:otherwise>
                </c:choose>
                <a href="${pageContext.request.contextPath}/about">About</a>
                <a href="${pageContext.request.contextPath}/contact">Contact</a>
                <span class="nav-user">
                    Hi, <c:out value="${sessionScope.user.fullName}"/>
                </span>
                <a class="btn btn-ghost btn-sm"
                   href="${pageContext.request.contextPath}/logout">Logout</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/about">About</a>
                <a href="${pageContext.request.contextPath}/contact">Contact</a>
                <a href="${pageContext.request.contextPath}/login">Login</a>
                <a class="btn btn-primary btn-sm"
                   href="${pageContext.request.contextPath}/register">Sign up</a>
            </c:otherwise>
        </c:choose>
    </nav>
</header>

<main class="site-main">
    <div class="container">

        <%-- Flash message (one-shot, stored in session) --%>
        <c:if test="${not empty sessionScope.flashMessage}">
            <div class="alert alert-success">
                <c:out value="${sessionScope.flashMessage}"/>
            </div>
            <c:remove var="flashMessage" scope="session"/>
        </c:if>

        <%-- Error / success surface from request scope --%>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-error">
                <c:out value="${errorMessage}"/>
            </div>
        </c:if>
        <c:if test="${not empty successMessage}">
            <div class="alert alert-success">
                <c:out value="${successMessage}"/>
            </div>
        </c:if>
