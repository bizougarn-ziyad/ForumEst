<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.university.forum.model.Module" %>
<%@ page import="com.university.forum.model.Student" %>
<%@ page import="com.university.forum.util.HtmlUtil" %>
<%
String contextPath = request.getContextPath();
Student student = (Student) session.getAttribute("loggedStudent");
List<Module> modules = (List<Module>) request.getAttribute("modules");
String studentName = student == null ? "Student" : HtmlUtil.escape(student.getFullName());
int moduleCount = modules == null ? 0 : modules.size();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Modules - University Forum</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="<%= contextPath %>/assets/css/style.css">
</head>
<body>
    <div class="page-shell">
        <header class="site-header">
            <div>
                <span class="brand-kicker">Campus discussion</span>
                <h1>University Forum</h1>
                <p class="header-subtitle">Welcome back, <strong><%= studentName %></strong>. Pick a module community.</p>
            </div>
            <div class="header-actions">
                <a class="button secondary" href="<%= contextPath %>/logout">Logout</a>
            </div>
        </header>

        <section class="intro-card">
            <div>
                <h2>Module Communities</h2>
                <p>Each board works like a classic forum: open module, post thread, reply, refresh.</p>
            </div>
            <span class="count-pill"><%= moduleCount %> active boards</span>
        </section>

        <section class="module-grid">
            <% if (modules == null || modules.isEmpty()) { %>
                <div class="empty-state">No modules found in the database.</div>
            <% } else { %>
                <% for (int i = 0; i < modules.size(); i++) { %>
                    <% Module module = modules.get(i); %>
                    <% String moduleName = module.getName() == null ? "Module" : module.getName(); %>
                    <% String moduleInitial = moduleName.isEmpty() ? "M" : moduleName.substring(0, 1).toUpperCase(); %>
                    <a class="module-card forum-card" style="--stagger:<%= i %>;" href="<%= contextPath %>/module?id=<%= module.getId() %>">
                        <div class="module-card-head">
                            <span class="module-badge"><%= HtmlUtil.escape(moduleInitial) %></span>
                            <span class="module-slug">/m/<%= HtmlUtil.escape(moduleName.toLowerCase().replace(" ", "-")) %></span>
                        </div>
                        <p class="module-title"><%= HtmlUtil.escape(moduleName) %></p>
                        <p class="module-description"><%= HtmlUtil.escape(module.getDescription()) %></p>
                        <span class="module-cta">Open board -></span>
                    </a>
                <% } %>
            <% } %>
        </section>
    </div>
</body>
</html>
