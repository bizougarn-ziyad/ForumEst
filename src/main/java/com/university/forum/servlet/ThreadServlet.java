package com.university.forum.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.university.forum.dao.ModuleDAO;
import com.university.forum.dao.ReplyDAO;
import com.university.forum.dao.ThreadDAO;
import com.university.forum.model.ForumThread;
import com.university.forum.model.Module;
import com.university.forum.model.Reply;
import com.university.forum.model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Displays a thread and handles reply creation.
 */
public class ThreadServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ThreadDAO threadDAO;
    private ReplyDAO replyDAO;
    private ModuleDAO moduleDAO;

    @Override
    public void init() throws ServletException {
        threadDAO = new ThreadDAO(getServletContext());
        replyDAO = new ReplyDAO(getServletContext());
        moduleDAO = new ModuleDAO(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int threadId = parseInt(request.getParameter("id"));
        if (threadId <= 0) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        int selectedParentReplyId = parseInt(request.getParameter("replyTo"));
        renderThreadPage(request, response, threadId, null, null, selectedParentReplyId);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        int threadId = parseInt(request.getParameter("threadId"));
        if (threadId <= 0) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        int selectedParentReplyId = parseInt(request.getParameter("parentReplyId"));
        if (selectedParentReplyId <= 0) {
            selectedParentReplyId = -1;
        }

        String content = normalize(request.getParameter("content"));
        if (content.isEmpty()) {
            renderThreadPage(request, response, threadId, "Reply content is required.", content, selectedParentReplyId);
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Student student = (Student) session.getAttribute("loggedStudent");
        if (student == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Reply reply = new Reply();
        reply.setThreadId(threadId);
        reply.setParentReplyId(selectedParentReplyId > 0 ? selectedParentReplyId : null);
        reply.setStudentId(student.getId());
        reply.setContent(content);

        try {
            if (selectedParentReplyId > 0 && !replyDAO.existsInThread(selectedParentReplyId, threadId)) {
                renderThreadPage(request, response, threadId, "Selected parent reply does not exist.", content, -1);
                return;
            }

            replyDAO.createReply(reply);
            response.sendRedirect(request.getContextPath() + "/thread?id=" + threadId);
        } catch (SQLException ex) {
            throw new ServletException("Unable to create reply.", ex);
        }
    }

    private void renderThreadPage(HttpServletRequest request, HttpServletResponse response, int threadId, String error,
            String draftReply, int selectedParentReplyId) throws ServletException, IOException {
        try {
            ForumThread thread = threadDAO.findById(threadId);
            if (thread == null) {
                response.sendRedirect(request.getContextPath() + "/home");
                return;
            }

            Module module = moduleDAO.findById(thread.getModuleId());
            List<Reply> replies = buildReplyDisplayOrder(replyDAO.findRepliesByThread(threadId));
            Reply selectedParentReply = findReplyById(replies, selectedParentReplyId);

            request.setAttribute("thread", thread);
            request.setAttribute("module", module);
            request.setAttribute("replies", replies);
            request.setAttribute("error", error);
            request.setAttribute("draftReply", draftReply == null ? "" : draftReply);
            request.setAttribute("selectedParentReplyId", selectedParentReply == null ? -1 : selectedParentReply.getId());
            request.setAttribute("selectedParentAuthor", selectedParentReply == null ? "" : selectedParentReply.getAuthorName());

            // Thread + replies are rendered server-side now, but this page is ready for future polling endpoints.
            request.getRequestDispatcher("/WEB-INF/views/thread.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load thread page.", ex);
        }
    }

    private List<Reply> buildReplyDisplayOrder(List<Reply> replies) {
        Map<Integer, List<Reply>> childrenByParent = new HashMap<>();
        for (Reply reply : replies) {
            childrenByParent.computeIfAbsent(reply.getParentReplyId(), key -> new ArrayList<>()).add(reply);
        }

        List<Reply> orderedReplies = new ArrayList<>(replies.size());
        Set<Integer> visited = new HashSet<>();

        addChildrenDepthFirst(null, 0, childrenByParent, orderedReplies, visited);

        // Keep orphan replies visible if a bad parent relation exists in DB.
        for (Reply reply : replies) {
            if (!visited.contains(reply.getId())) {
                addReplyBranch(reply, 0, childrenByParent, orderedReplies, visited);
            }
        }
        return orderedReplies;
    }

    private void addChildrenDepthFirst(Integer parentReplyId, int depth, Map<Integer, List<Reply>> childrenByParent,
            List<Reply> orderedReplies, Set<Integer> visited) {
        List<Reply> children = childrenByParent.get(parentReplyId);
        if (children == null || children.isEmpty()) {
            return;
        }

        for (Reply child : children) {
            addReplyBranch(child, depth, childrenByParent, orderedReplies, visited);
        }
    }

    private void addReplyBranch(Reply reply, int depth, Map<Integer, List<Reply>> childrenByParent, List<Reply> orderedReplies,
            Set<Integer> visited) {
        if (visited.contains(reply.getId())) {
            return;
        }

        reply.setDepth(depth);
        orderedReplies.add(reply);
        visited.add(reply.getId());

        addChildrenDepthFirst(reply.getId(), depth + 1, childrenByParent, orderedReplies, visited);
    }

    private Reply findReplyById(List<Reply> replies, int replyId) {
        if (replyId <= 0) {
            return null;
        }
        for (Reply reply : replies) {
            if (reply.getId() == replyId) {
                return reply;
            }
        }
        return null;
    }

    private int parseInt(String value) {
        if (value == null || value.isBlank()) {
            return -1;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
