package com.university.forum.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.university.forum.model.Student;
import com.university.forum.util.DBUtil;

import jakarta.servlet.ServletContext;

/**
 * DAO for student authentication.
 */
public class StudentDAO {

    private static final String AUTH_SQL =
            "SELECT id, card_id, full_name FROM students WHERE card_id = ? AND password = ?";
    private static final String EXISTS_CARD_ID_SQL =
            "SELECT 1 FROM students WHERE card_id = ?";
    private static final String EXISTS_SCHOOL_EMAIL_SQL =
            "SELECT 1 FROM students WHERE school_email = ?";
    private static final String CREATE_STUDENT_SQL =
            "INSERT INTO students (card_id, full_name, first_name, last_name, school_email, password, created_at) "
                    + "VALUES (?, ?, ?, ?, ?, ?, NOW())";

    private final ServletContext context;

    public StudentDAO(ServletContext context) {
        this.context = context;
    }

    public Student authenticate(String cardId, String password) throws SQLException {
        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(AUTH_SQL)) {

            statement.setString(1, cardId);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                return new Student(resultSet.getInt("id"), resultSet.getString("card_id"),
                        resultSet.getString("full_name"));
            }
        }
    }

    public boolean cardIdExists(String cardId) throws SQLException {
        return existsByValue(EXISTS_CARD_ID_SQL, cardId);
    }

    public boolean schoolEmailExists(String schoolEmail) throws SQLException {
        return existsByValue(EXISTS_SCHOOL_EMAIL_SQL, schoolEmail);
    }

    public void createStudent(String firstName, String lastName, String schoolEmail, String cardId, String password)
            throws SQLException {
        String fullName = firstName + " " + lastName;

        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(CREATE_STUDENT_SQL)) {
            statement.setString(1, cardId);
            statement.setString(2, fullName);
            statement.setString(3, firstName);
            statement.setString(4, lastName);
            statement.setString(5, schoolEmail);
            statement.setString(6, password);
            statement.executeUpdate();
        }
    }

    private boolean existsByValue(String sql, String value) throws SQLException {
        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, value);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
}
