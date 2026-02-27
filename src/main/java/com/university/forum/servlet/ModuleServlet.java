package com.university.forum.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.university.forum.dao.ModuleDAO;
import com.university.forum.dao.ThreadDAO;
import com.university.forum.model.ForumThread;
import com.university.forum.model.Module;
import com.university.forum.model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Displays threads in a module and handles thread creation.
 */
public class ModuleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ModuleDAO moduleDAO;
    private ThreadDAO threadDAO;

    @Override
    public void init() throws ServletException {
        moduleDAO = new ModuleDAO(getServletContext());
        threadDAO = new ThreadDAO(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int moduleId = parseInt(request.getParameter("id"));
        if (moduleId <= 0) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        renderModulePage(request, response, moduleId, null, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        int moduleId = parseInt(request.getParameter("moduleId"));
        if (moduleId <= 0) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        String title = normalize(request.getParameter("title"));
        String content = normalize(request.getParameter("content"));

        if (title.isEmpty() || content.isEmpty()) {
            renderModulePage(request, response, moduleId, "Title and content are required.", title, content);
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

        ForumThread thread = new ForumThread();
        thread.setModuleId(moduleId);
        thread.setStudentId(student.getId());
        thread.setTitle(title);
        thread.setContent(content);

        try {
            threadDAO.createThread(thread);
            response.sendRedirect(request.getContextPath() + "/module?id=" + moduleId);
        } catch (SQLException ex) {
            throw new ServletException("Unable to create thread.", ex);
        }
    }

    private void renderModulePage(HttpServletRequest request, HttpServletResponse response, int moduleId, String error,
            String draftTitle, String draftContent) throws ServletException, IOException {
        try {
            Module module = moduleDAO.findById(moduleId);
            if (module == null) {
                response.sendRedirect(request.getContextPath() + "/home");
                return;
            }

            List<ForumThread> threads = threadDAO.findThreadsByModule(moduleId);
            request.setAttribute("module", module);
            request.setAttribute("threads", threads);
            request.setAttribute("error", error);
            request.setAttribute("draftTitle", draftTitle == null ? "" : draftTitle);
            request.setAttribute("draftContent", draftContent == null ? "" : draftContent);
            request.getRequestDispatcher("/WEB-INF/views/module.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load module page.", ex);
        }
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
