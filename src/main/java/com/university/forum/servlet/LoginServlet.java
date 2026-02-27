package com.university.forum.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.university.forum.dao.StudentDAO;
import com.university.forum.model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Handles login form display and authentication.
 */
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private StudentDAO studentDAO;

    @Override
    public void init() throws ServletException {
        studentDAO = new StudentDAO(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("loggedStudent") != null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String cardId = normalize(request.getParameter("cardId"));
        String password = normalize(request.getParameter("password"));

        if (cardId.isEmpty() || password.isEmpty()) {
            request.setAttribute("error", "Student card ID and password are required.");
            request.setAttribute("cardId", cardId);
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        try {
            Student student = studentDAO.authenticate(cardId, password);
            if (student == null) {
                request.setAttribute("error", "Invalid student card ID or password.");
                request.setAttribute("cardId", cardId);
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }

            HttpSession session = request.getSession(true);
            session.setAttribute("loggedStudent", student);
            response.sendRedirect(request.getContextPath() + "/home");
        } catch (SQLException ex) {
            throw new ServletException("Unable to authenticate student.", ex);
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
