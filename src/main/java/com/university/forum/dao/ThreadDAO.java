package com.university.forum.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.university.forum.model.ForumThread;
import com.university.forum.util.DBUtil;

import jakarta.servlet.ServletContext;

/**
 * DAO for thread CRUD operations.
 */
public class ThreadDAO {

    private static final String THREAD_SELECT_BASE = """
            SELECT t.id, t.module_id, t.student_id, t.title, t.content, t.created_at,
                   s.full_name AS author_name
            FROM threads t
            INNER JOIN students s ON s.id = t.student_id
            """;

    private final ServletContext context;

    public ThreadDAO(ServletContext context) {
        this.context = context;
    }

    public List<ForumThread> findThreadsByModule(int moduleId) throws SQLException {
        String sql = THREAD_SELECT_BASE + " WHERE t.module_id = ? ORDER BY t.created_at DESC";
        List<ForumThread> threads = new ArrayList<>();

        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, moduleId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    threads.add(mapThread(resultSet));
                }
            }
        }
        return threads;
    }

    public ForumThread findById(int threadId) throws SQLException {
        String sql = THREAD_SELECT_BASE + " WHERE t.id = ?";

        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, threadId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return mapThread(resultSet);
            }
        }
    }

    public int createThread(ForumThread thread) throws SQLException {
        String sql = """
                INSERT INTO threads (module_id, student_id, title, content, created_at)
                VALUES (?, ?, ?, ?, NOW())
                """;

        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, thread.getModuleId());
            statement.setInt(2, thread.getStudentId());
            statement.setString(3, thread.getTitle());
            statement.setString(4, thread.getContent());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                return -1;
            }
        }
    }

    private ForumThread mapThread(ResultSet resultSet) throws SQLException {
        return new ForumThread(resultSet.getInt("id"), resultSet.getInt("module_id"), resultSet.getInt("student_id"),
                resultSet.getString("title"), resultSet.getString("content"), resultSet.getString("author_name"),
                resultSet.getTimestamp("created_at"));
    }
}
