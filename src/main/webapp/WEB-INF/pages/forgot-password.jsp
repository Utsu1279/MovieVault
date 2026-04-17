<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<% request.setAttribute("pageTitle", "Forgot Password"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="auth-wrapper">
    <div class="auth-card">
        <div class="brand">MOVIEVAULT</div>
        <div class="subtitle">Reset your password</div>

        <form method="post"
              action="${pageContext.request.contextPath}/forgot-password"
              novalidate>
            <div class="form-group">
                <label for="email">Email</label>
                <input type="email" id="email" name="email" required
                       value="<c:out value='${email}'/>"
                       placeholder="Your account email" autofocus/>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn btn-primary" style="width:100%">
                    Send reset link
                </button>
            </div>
        </form>

        <c:if test="${not empty resetLink}">
            <div class="alert alert-info" style="margin-top:1.2rem">
                <strong>Reset link generated:</strong><br>
                <a href="${resetLink}">${resetLink}</a>
                <div style="font-size:0.8rem; margin-top:0.4rem; color:var(--txt-3)">
                    (In production this would be emailed to you.
                    The link expires in 30 minutes.)
                </div>
            </div>
        </c:if>

        <div class="auth-footer">
            Remembered it?
            <a href="${pageContext.request.contextPath}/login">Back to login</a>
        </div>
    </div>
</div>

<jsp:include page="_layout/footer.jsp"/>
