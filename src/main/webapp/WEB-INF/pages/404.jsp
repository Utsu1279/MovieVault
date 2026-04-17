<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" isErrorPage="true" trimDirectiveWhitespaces="true" %>
<% request.setAttribute("pageTitle", "Not Found"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="error-hero">
    <div>
        <div class="code">404</div>
        <h2>Page not found</h2>
        <p>
            The page you're looking for doesn't exist, or the link you
            followed is out of date. Try heading back to the dashboard.
        </p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/">
            Back to home
        </a>
    </div>
</div>

<jsp:include page="_layout/footer.jsp"/>
