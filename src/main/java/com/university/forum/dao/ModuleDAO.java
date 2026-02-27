package com.university.forum.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.university.forum.model.Module;
import com.university.forum.util.DBUtil;

import jakarta.servlet.ServletContext;

/**
 * DAO for module/category data.
 */
public class ModuleDAO {

    private final ServletContext context;

    public ModuleDAO(ServletContext context) {
        this.context = context;
    }

    public List<Module> findAllModules() throws SQLException {
        String sql = "SELECT id, name, description FROM modules ORDER BY name ASC";
        List<Module> modules = new ArrayList<>();

        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                modules.add(new Module(resultSet.getInt("id"), resultSet.getString("name"),
                        resultSet.getString("description")));
            }
        }
        return modules;
    }

    public Module findById(int moduleId) throws SQLException {
        String sql = "SELECT id, name, description FROM modules WHERE id = ?";

        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, moduleId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new Module(resultSet.getInt("id"), resultSet.getString("name"),
                        resultSet.getString("description"));
            }
        }
    }
}
