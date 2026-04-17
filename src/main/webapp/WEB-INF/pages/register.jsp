<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<% request.setAttribute("pageTitle", "Create Account"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="auth-wrapper">
    <div class="auth-card" style="max-width:480px">
        <div class="brand">MOVIEVAULT</div>
        <div class="subtitle">Create your account to start tracking movies</div>

        <form method="post" action="${pageContext.request.contextPath}/register" novalidate>
            <div class="form-group">
                <label for="fullName">Full Name</label>
                <input type="text" id="fullName" name="fullName" required
                       value="<c:out value='${fullName}'/>"
                       placeholder="Your full name" autofocus/>
            </div>

            <div class="form-group">
                <label for="email">Email</label>
                <input type="email" id="email" name="email" required
                       value="<c:out value='${email}'/>"
                       placeholder="you@example.com"/>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" required
                           placeholder="At least 8 characters"/>
                </div>
                <div class="form-group">
                    <label for="confirmPassword">Confirm</label>
                    <input type="password" id="confirmPassword"
                           name="confirmPassword" required
                           placeholder="Repeat password"/>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary" style="width:100%">
                    Create account
                </button>
            </div>
        </form>

        <div class="auth-footer">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login">Log in</a>
        </div>
    </div>
</div>

<jsp:include page="_layout/footer.jsp"/>
