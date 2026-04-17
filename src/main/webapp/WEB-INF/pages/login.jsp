<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<% request.setAttribute("pageTitle", "Login"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="auth-wrapper">
    <div class="auth-card">
        <div class="brand">MOVIEVAULT</div>
        <div class="subtitle">Welcome back - sign in to continue</div>

        <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
            <div class="form-group">
                <label for="email">Email</label>
                <input type="email" id="email" name="email" required
                       value="<c:out value='${email}'/>"
                       placeholder="you@example.com" autofocus/>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" required
                       placeholder="Your password"/>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary" style="width:100%">
                    Log in
                </button>
            </div>
        </form>

        <div class="auth-footer">
            <a href="${pageContext.request.contextPath}/forgot-password">
                Forgot your password?
            </a>
            <br><br>
            Don't have an account?
            <a href="${pageContext.request.contextPath}/register">Create one</a>
        </div>
    </div>
</div>

<jsp:include page="_layout/footer.jsp"/>
