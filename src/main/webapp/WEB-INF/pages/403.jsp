<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" isErrorPage="true" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<% request.setAttribute("pageTitle", "Access Denied"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="error-hero">
    <div>
        <div class="code">403</div>
        <h2>Access denied</h2>
        <p>
            <c:choose>
                <c:when test="${not empty errorMessage}">
                    <c:out value="${errorMessage}"/>
                </c:when>
                <c:otherwise>
                    You don't have permission to view this page.
                </c:otherwise>
            </c:choose>
        </p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/">
            Back to home
        </a>
    </div>
</div>

<jsp:include page="_layout/footer.jsp"/>
