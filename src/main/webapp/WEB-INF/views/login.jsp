<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.university.forum.util.HtmlUtil" %>
<%
String contextPath = request.getContextPath();
String error = (String) request.getAttribute("error");
String cardId = (String) request.getAttribute("cardId");
boolean loggedOut = "1".equals(request.getParameter("logout"));
boolean registered = "1".equals(request.getParameter("registered"));
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login - University Forum</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="<%= contextPath %>/assets/css/style.css">
</head>
<body class="auth-page">
    <div class="auth-shell">
        <section class="auth-showcase">
            <span class="brand-kicker">Campus network</span>
            <h1>University Forum</h1>
            <p>
                Join module communities, ask questions, and discuss assignments in a focused,
                classic forum experience.
            </p>
            <div class="auth-chip-grid">
                <span class="auth-chip">AI</span>
                <span class="auth-chip">Python</span>
                <span class="auth-chip">C</span>
                <span class="auth-chip">Databases</span>
                <span class="auth-chip">Java</span>
                <span class="auth-chip">Web Dev</span>
            </div>
        </section>

        <section class="auth-card">
            <h2>Student Login</h2>
            <p class="muted">Use your student card ID and password.</p>

            <% if (loggedOut) { %>
                <p class="success-message">You have been logged out successfully.</p>
            <% } %>
            <% if (registered) { %>
                <p class="success-message">Account created successfully. You can login now.</p>
            <% } %>

            <% if (error != null) { %>
                <p class="error-message"><%= HtmlUtil.escape(error) %></p>
            <% } %>

            <form action="<%= contextPath %>/login" method="post" class="stack">
                <label for="cardId">Student Card ID</label>
                <input id="cardId" name="cardId" type="text" maxlength="30"
                       value="<%= HtmlUtil.escape(cardId) %>" required>

                <label for="password">Password</label>
                <input id="password" name="password" type="password" maxlength="100" required>

                <button type="submit" class="button">Login to Forum</button>
            </form>
            <p class="auth-switch">
                New student? <a href="<%= contextPath %>/signup">Create an account</a>
            </p>
        </section>
    </div>
</body>
</html>
