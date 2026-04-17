<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" isErrorPage="true" trimDirectiveWhitespaces="true" %>
<% request.setAttribute("pageTitle", "Something went wrong"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="error-hero">
    <div>
        <div class="code">500</div>
        <h2>Something went wrong</h2>
        <p>
            The server encountered an unexpected problem while handling
            your request. Our team has been notified - please try again
            in a moment.
        </p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/">
            Back to home
        </a>
    </div>
</div>

<jsp:include page="_layout/footer.jsp"/>
