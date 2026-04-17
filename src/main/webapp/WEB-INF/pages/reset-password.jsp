<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<% request.setAttribute("pageTitle", "Reset Password"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="auth-wrapper">
    <div class="auth-card">
        <div class="brand">MOVIEVAULT</div>
        <div class="subtitle">Set a new password</div>

        <form method="post"
              action="${pageContext.request.contextPath}/reset-password"
              novalidate>
            <input type="hidden" name="token" value="<c:out value='${token}'/>"/>

            <div class="form-group">
                <label for="password">New Password</label>
                <input type="password" id="password" name="password" required
                       placeholder="At least 8 characters" autofocus/>
            </div>
            <div class="form-group">
                <label for="confirmPassword">Confirm</label>
                <input type="password" id="confirmPassword"
                       name="confirmPassword" required
                       placeholder="Repeat new password"/>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn btn-primary" style="width:100%">
                    Reset password
                </button>
            </div>
        </form>

        <div class="auth-footer">
            <a href="${pageContext.request.contextPath}/login">Back to login</a>
        </div>
    </div>
</div>

<jsp:include page="_layout/footer.jsp"/>
