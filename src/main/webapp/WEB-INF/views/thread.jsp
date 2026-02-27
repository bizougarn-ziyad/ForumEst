<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.university.forum.model.Module" %>
<%@ page import="com.university.forum.model.ForumThread" %>
<%@ page import="com.university.forum.model.Reply" %>
<%@ page import="com.university.forum.model.Student" %>
<%@ page import="com.university.forum.util.DateUtil" %>
<%@ page import="com.university.forum.util.HtmlUtil" %>
<%
String contextPath = request.getContextPath();
Student student = (Student) session.getAttribute("loggedStudent");
ForumThread thread = (ForumThread) request.getAttribute("thread");
Module module = (Module) request.getAttribute("module");
List<Reply> replies = (List<Reply>) request.getAttribute("replies");
String error = (String) request.getAttribute("error");
String draftReply = (String) request.getAttribute("draftReply");
Integer selectedParentReplyIdObj = (Integer) request.getAttribute("selectedParentReplyId");
int selectedParentReplyId = selectedParentReplyIdObj == null ? -1 : selectedParentReplyIdObj.intValue();
String selectedParentAuthor = (String) request.getAttribute("selectedParentAuthor");
if (selectedParentAuthor == null) {
    selectedParentAuthor = "";
}
int replyCount = replies == null ? 0 : replies.size();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><%= HtmlUtil.escape(thread.getTitle()) %> - University Forum</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="<%= contextPath %>/assets/css/style.css">
</head>
<body>
    <div class="page-shell">
        <header class="site-header">
            <div>
                <span class="brand-kicker">Discussion thread</span>
                <h1><%= HtmlUtil.escape(thread.getTitle()) %></h1>
                <p class="header-subtitle">
                    in <a href="<%= contextPath %>/module?id=<%= module.getId() %>"><%= HtmlUtil.escape(module.getName()) %></a>
                </p>
            </div>
            <div class="header-actions">
                <a class="button secondary" href="<%= contextPath %>/module?id=<%= module.getId() %>">Back to Module</a>
                <a class="button secondary" href="<%= contextPath %>/logout">Logout</a>
            </div>
        </header>

        <div class="forum-layout">
            <aside class="side-column">
                <section class="card">
                    <h2><%= selectedParentReplyId > 0 ? "Reply to " + HtmlUtil.escape(selectedParentAuthor) : "Add Reply" %></h2>
                    <p class="muted">Replying as <strong><%= HtmlUtil.escape(student.getFullName()) %></strong></p>

                    <% if (selectedParentReplyId > 0) { %>
                        <p class="replying-to">
                            Replying to comment #<strong><%= selectedParentReplyId %></strong>
                            by <strong><%= HtmlUtil.escape(selectedParentAuthor) %></strong>.
                            <a href="<%= contextPath %>/thread?id=<%= thread.getId() %>">Cancel</a>
                        </p>
                    <% } %>

                    <% if (error != null) { %>
                        <p class="error-message"><%= HtmlUtil.escape(error) %></p>
                    <% } %>

                    <form action="<%= contextPath %>/thread" method="post" class="stack">
                        <input type="hidden" name="threadId" value="<%= thread.getId() %>">
                        <input type="hidden" name="parentReplyId" value="<%= selectedParentReplyId > 0 ? selectedParentReplyId : "" %>">

                        <label for="content">Your Reply</label>
                        <textarea id="content" name="content" rows="6" required><%= HtmlUtil.escape(draftReply) %></textarea>

                        <button type="submit" class="button">Post Reply</button>
                    </form>
                </section>

                <section class="card">
                    <h2>Reply Tips</h2>
                    <ul class="info-list">
                        <li>Answer the exact question before adding extra context.</li>
                        <li>Share code snippets when discussing implementation.</li>
                        <li>Reference lecture sections or assignment parts where possible.</li>
                    </ul>
                </section>
            </aside>

            <main class="main-column">
                <section class="card list-card">
                    <div class="list-header">
                        <h2>Conversation</h2>
                        <span class="count-pill"><%= replyCount %> replies</span>
                    </div>

                    <article class="thread-card forum-card" style="--stagger:0;">
                        <div class="vote-rail" aria-hidden="true">
                            <span>+</span>
                            <span class="vote-dot"></span>
                            <span>-</span>
                        </div>

                        <div class="thread-content">
                            <span class="thread-label">Original Post</span>
                            <p class="thread-body"><%= HtmlUtil.escape(thread.getContent()) %></p>
                            <div class="thread-meta">
                                <span>By <strong><%= HtmlUtil.escape(thread.getAuthorName()) %></strong></span>
                                <span><%= DateUtil.format(thread.getCreatedAt()) %></span>
                            </div>
                        </div>
                    </article>

                    <% if (replies == null || replies.isEmpty()) { %>
                        <div class="empty-state">No replies yet. Add the first response.</div>
                    <% } else { %>
                        <% for (int i = 0; i < replies.size(); i++) { %>
                            <% Reply reply = replies.get(i); %>
                            <% String authorName = reply.getAuthorName() == null ? "U" : reply.getAuthorName(); %>
                            <% String authorInitial = authorName.isEmpty() ? "U" : authorName.substring(0, 1).toUpperCase(); %>
                            <% boolean nestedReply = reply.getDepth() > 0; %>
                            <article class="reply-card forum-card <%= nestedReply ? "nested" : "" %>"
                                     style="--stagger:<%= i + 1 %>; --depth:<%= reply.getDepth() %>;">
                                <div class="reply-avatar"><%= HtmlUtil.escape(authorInitial) %></div>
                                <div>
                                    <p class="reply-text"><%= HtmlUtil.escape(reply.getContent()) %></p>
                                    <div class="thread-meta reply-meta-row">
                                        <span>By <strong><%= HtmlUtil.escape(authorName) %></strong></span>
                                        <span><%= DateUtil.format(reply.getCreatedAt()) %></span>
                                        <a class="reply-action" href="<%= contextPath %>/thread?id=<%= thread.getId() %>&replyTo=<%= reply.getId() %>">
                                            Reply
                                        </a>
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
