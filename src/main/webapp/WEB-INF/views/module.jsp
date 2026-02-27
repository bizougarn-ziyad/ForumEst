<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.university.forum.model.Module" %>
<%@ page import="com.university.forum.model.ForumThread" %>
<%@ page import="com.university.forum.model.Student" %>
<%@ page import="com.university.forum.util.DateUtil" %>
<%@ page import="com.university.forum.util.HtmlUtil" %>
<%
String contextPath = request.getContextPath();
Student student = (Student) session.getAttribute("loggedStudent");
Module module = (Module) request.getAttribute("module");
List<ForumThread> threads = (List<ForumThread>) request.getAttribute("threads");
String error = (String) request.getAttribute("error");
String draftTitle = (String) request.getAttribute("draftTitle");
String draftContent = (String) request.getAttribute("draftContent");
int threadCount = threads == null ? 0 : threads.size();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><%= HtmlUtil.escape(module.getName()) %> - University Forum</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="<%= contextPath %>/assets/css/style.css">
</head>
<body>
    <div class="page-shell">
        <header class="site-header">
            <div>
                <span class="brand-kicker">Module board</span>
                <h1><%= HtmlUtil.escape(module.getName()) %></h1>
                <p class="header-subtitle"><%= HtmlUtil.escape(module.getDescription()) %></p>
            </div>
            <div class="header-actions">
                <a class="button secondary" href="<%= contextPath %>/home">All Modules</a>
                <a class="button secondary" href="<%= contextPath %>/logout">Logout</a>
            </div>
        </header>

        <div class="forum-layout">
            <aside class="side-column">
                <section class="card compose-card">
                    <h2>Create New Thread</h2>
                    <p class="muted">Posting as <strong><%= HtmlUtil.escape(student.getFullName()) %></strong></p>

                    <% if (error != null) { %>
                        <p class="error-message"><%= HtmlUtil.escape(error) %></p>
                    <% } %>

                    <form action="<%= contextPath %>/module" method="post" class="stack">
                        <input type="hidden" name="moduleId" value="<%= module.getId() %>">

                        <label for="title">Thread Title</label>
                        <input id="title" name="title" type="text" maxlength="200"
                               value="<%= HtmlUtil.escape(draftTitle) %>" required>

                        <label for="content">Thread Content</label>
                        <textarea id="content" name="content" rows="7" required><%= HtmlUtil.escape(draftContent) %></textarea>

                        <button type="submit" class="button">Publish Thread</button>
                    </form>
                </section>

                <section class="card">
                    <h2>Board Guidelines</h2>
                    <ul class="info-list">
                        <li>Use clear titles so classmates can find topics fast.</li>
                        <li>Include assignment or lecture context in your question.</li>
                        <li>Keep replies constructive and academic.</li>
                    </ul>
                </section>
            </aside>

            <main class="main-column">
                <section class="card list-card">
                    <div class="list-header">
                        <h2>Thread Feed</h2>
                        <span class="count-pill"><%= threadCount %> threads</span>
                    </div>

                    <% if (threads == null || threads.isEmpty()) { %>
                        <div class="empty-state">No threads yet. Be the first to start the discussion.</div>
                    <% } else { %>
                        <% for (int i = 0; i < threads.size(); i++) { %>
                            <% ForumThread thread = threads.get(i); %>
                            <article class="thread-card forum-card" style="--stagger:<%= i %>;">
                                <div class="vote-rail" aria-hidden="true">
                                    <span>+</span>
                                    <span class="vote-dot"></span>
                                    <span>-</span>
                                </div>

                                <div class="thread-content">
                                    <h3 class="thread-title">
                                        <a href="<%= contextPath %>/thread?id=<%= thread.getId() %>">
                                            <%= HtmlUtil.escape(thread.getTitle()) %>
                                        </a>
                                    </h3>
                                    <p class="thread-body"><%= HtmlUtil.escape(thread.getContent()) %></p>
                                    <div class="thread-meta">
                                        <span>Posted by <strong><%= HtmlUtil.escape(thread.getAuthorName()) %></strong></span>
                                        <span><%= DateUtil.format(thread.getCreatedAt()) %></span>
                                    </div>
                                </div>
                            </article>
                        <% } %>
                    <% } %>
                </section>
            </main>
        </div>
    </div>
</body>
</html>
