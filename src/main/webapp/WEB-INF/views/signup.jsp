<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.university.forum.util.HtmlUtil" %>
<%
String contextPath = request.getContextPath();
String error = (String) request.getAttribute("error");
String firstName = (String) request.getAttribute("firstName");
String lastName = (String) request.getAttribute("lastName");
String schoolEmail = (String) request.getAttribute("schoolEmail");
String cardId = (String) request.getAttribute("cardId");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Sign Up - University Forum</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="<%= contextPath %>/assets/css/style.css">
</head>
<body class="auth-page">
    <div class="auth-shell">
        <section class="auth-showcase">
            <span class="brand-kicker">New account</span>
            <h1>Create Student Account</h1>
            <p>
                Register with your university-assigned email and student card ID to join
                module discussions.
            </p>
            <div class="auth-chip-grid">
                <span class="auth-chip">First Name</span>
                <span class="auth-chip">Last Name</span>
                <span class="auth-chip">School Email</span>
                <span class="auth-chip">Student Card ID</span>
                <span class="auth-chip">Password</span>
            </div>
        </section>

        <section class="auth-card">
            <h2>Sign Up</h2>
            <p class="muted">Fill in all required fields.</p>

            <% if (error != null) { %>
                <p class="error-message"><%= HtmlUtil.escape(error) %></p>
            <% } %>

            <form action="<%= contextPath %>/signup" method="post" class="stack">
                <label for="firstName">First Name</label>
                <input id="firstName" name="firstName" type="text" maxlength="60"
                       value="<%= HtmlUtil.escape(firstName) %>" required>

                <label for="lastName">Last Name</label>
                <input id="lastName" name="lastName" type="text" maxlength="60"
                       value="<%= HtmlUtil.escape(lastName) %>" required>

                <label for="schoolEmail">School Email</label>
                <input id="schoolEmail" name="schoolEmail" type="email" maxlength="160"
                       value="<%= HtmlUtil.escape(schoolEmail) %>" required>

                <label for="cardId">Student Card ID</label>
                <input id="cardId" name="cardId" type="text" maxlength="30"
                       value="<%= HtmlUtil.escape(cardId) %>" required>

                <label for="password">Password</label>
                <input id="password" name="password" type="password" maxlength="100" required>

                <button type="submit" class="button">Create Account</button>
            </form>
            <p class="auth-switch">
                Already have an account? <a href="<%= contextPath %>/login">Back to login</a>
            </p>
        </section>
    </div>
</body>
</html>
