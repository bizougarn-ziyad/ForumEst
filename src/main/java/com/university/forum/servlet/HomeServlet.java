package com.university.forum.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.university.forum.dao.ModuleDAO;
import com.university.forum.model.Module;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Shows all module groups after login.
 */
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ModuleDAO moduleDAO;

    @Override
    public void init() throws ServletException {
        moduleDAO = new ModuleDAO(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            List<Module> modules = moduleDAO.findAllModules();
            request.setAttribute("modules", modules);
            request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load modules.", ex);
        }
    }
}
