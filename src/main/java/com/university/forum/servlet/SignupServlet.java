package com.university.forum.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.regex.Pattern;

import com.university.forum.dao.StudentDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Handles student signup and account creation.
 */
public class SignupServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Pattern EMAIL_PATTERN = Pattern
            .compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private StudentDAO studentDAO;
    private String schoolEmailDomain;

    @Override
    public void init() throws ServletException {
        studentDAO = new StudentDAO(getServletContext());
        schoolEmailDomain = normalize(getServletContext().getInitParameter("school.email.domain")).toLowerCase(Locale.ROOT);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("loggedStudent") != null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String firstName = normalize(request.getParameter("firstName"));
        String lastName = normalize(request.getParameter("lastName"));
        String schoolEmail = normalize(request.getParameter("schoolEmail")).toLowerCase(Locale.ROOT);
        String cardId = normalize(request.getParameter("cardId"));
        String password = normalize(request.getParameter("password"));

        setFormAttributes(request, firstName, lastName, schoolEmail, cardId);

        if (firstName.isEmpty() || lastName.isEmpty() || schoolEmail.isEmpty() || cardId.isEmpty() || password.isEmpty()) {
            request.setAttribute("error", "All fields are required.");
            request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
            return;
        }

        if (!EMAIL_PATTERN.matcher(schoolEmail).matches()) {
            request.setAttribute("error", "Please enter a valid school email address.");
            request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
            return;
        }

        if (!isAllowedSchoolEmail(schoolEmail)) {
            request.setAttribute("error", "School email must end with " + schoolEmailDomain + ".");
            request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
            return;
        }

        try {
            if (studentDAO.cardIdExists(cardId)) {
                request.setAttribute("error", "Student card ID is already registered.");
                request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
                return;
            }

            if (studentDAO.schoolEmailExists(schoolEmail)) {
                request.setAttribute("error", "School email is already registered.");
                request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
                return;
            }

            studentDAO.createStudent(firstName, lastName, schoolEmail, cardId, password);
            response.sendRedirect(request.getContextPath() + "/login?registered=1");
        } catch (SQLException ex) {
            throw new ServletException("Unable to create student account.", ex);
        }
    }

    private boolean isAllowedSchoolEmail(String schoolEmail) {
        if (schoolEmailDomain.isEmpty()) {
            return true;
        }
        return schoolEmail.endsWith(schoolEmailDomain);
    }

    private void setFormAttributes(HttpServletRequest request, String firstName, String lastName, String schoolEmail,
            String cardId) {
        request.setAttribute("firstName", firstName);
        request.setAttribute("lastName", lastName);
        request.setAttribute("schoolEmail", schoolEmail);
        request.setAttribute("cardId", cardId);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
