<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<% request.setAttribute("pageTitle", "Contact Us"); %>
<jsp:include page="_layout/header.jsp"/>

<div class="page-head">
    <h1>Contact Us</h1>
</div>

<div class="two-col">
    <div class="main">
        <div class="card">
            <h2>Send a message</h2>
            <p style="color:var(--txt-3); margin-top:0">
                Questions, feedback or support requests - we'd love to hear from you.
            </p>
            <form method="post"
                  action="${pageContext.request.contextPath}/contact"
                  novalidate>
                <div class="form-row">
                    <div class="form-group">
                        <label for="name">Your Name</label>
                        <input type="text" id="name" name="name" required
                               value="<c:out value='${name}'/>"/>
                    </div>
                    <div class="form-group">
                        <label for="email">Email</label>
                        <input type="email" id="email" name="email" required
                               value="<c:out value='${email}'/>"/>
                    </div>
                </div>
                <div class="form-group">
                    <label for="subject">Subject</label>
                    <input type="text" id="subject" name="subject" required
                           value="<c:out value='${subject}'/>"/>
                </div>
                <div class="form-group">
                    <label for="message">Message</label>
                    <textarea id="message" name="message" required
                              rows="6"><c:out value="${message}"/></textarea>
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">Send Message</button>
                </div>
            </form>
        </div>
    </div>

    <aside class="side">
        <div class="card" style="padding:1.2rem">
            <h3>Reach us directly</h3>
            <ul class="mini-list">
                <li><span>Email</span>
                    <span class="hint">support@movievault.local</span></li>
                <li><span>Phone</span>
                    <span class="hint">+977 1-111-222-333</span></li>
                <li><span>Hours</span>
                    <span class="hint">Mon - Fri, 9 - 18 NPT</span></li>
            </ul>
            <p style="font-size:0.85rem; color:var(--txt-3); margin-top:1rem">
                We typically respond within one working day.
            </p>
        </div>
    </aside>
</div>

<jsp:include page="_layout/footer.jsp"/>
