package com.university.forum.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.university.forum.model.Reply;
import com.university.forum.util.DBUtil;

import jakarta.servlet.ServletContext;

/**
 * DAO for thread replies.
 */
public class ReplyDAO {

    private static final String REPLY_SELECT_BASE = """
            SELECT r.id, r.thread_id, r.parent_reply_id, r.student_id, r.content, r.created_at,
                   s.full_name AS author_name
            FROM replies r
            INNER JOIN students s ON s.id = r.student_id
            """;
    private static final String EXISTS_IN_THREAD_SQL = """
            SELECT 1
            FROM replies
            WHERE id = ? AND thread_id = ?
            """;

    private final ServletContext context;

    public ReplyDAO(ServletContext context) {
        this.context = context;
    }

    public List<Reply> findRepliesByThread(int threadId) throws SQLException {
        String sql = REPLY_SELECT_BASE + " WHERE r.thread_id = ? ORDER BY r.created_at ASC";
        List<Reply> replies = new ArrayList<>();

        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, threadId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    replies.add(mapReply(resultSet));
                }
            }
        }
        return replies;
    }

    public void createReply(Reply reply) throws SQLException {
        String sql = """
                INSERT INTO replies (thread_id, parent_reply_id, student_id, content, created_at)
                VALUES (?, ?, ?, ?, NOW())
                """;

        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reply.getThreadId());
            if (reply.getParentReplyId() == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, reply.getParentReplyId());
            }
            statement.setInt(3, reply.getStudentId());
            statement.setString(4, reply.getContent());
            statement.executeUpdate();
        }
    }

    public boolean existsInThread(int replyId, int threadId) throws SQLException {
        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(EXISTS_IN_THREAD_SQL)) {
            statement.setInt(1, replyId);
            statement.setInt(2, threadId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    /**
     * Optional helper that makes future AJAX polling easy.
     */
    public List<Reply> findRepliesAfterId(int threadId, int lastReplyId) throws SQLException {
        String sql = REPLY_SELECT_BASE + " WHERE r.thread_id = ? AND r.id > ? ORDER BY r.created_at ASC";
        List<Reply> replies = new ArrayList<>();

        try (Connection connection = DBUtil.getConnection(context);
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, threadId);
            statement.setInt(2, lastReplyId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    replies.add(mapReply(resultSet));
                }
            }
        }
        return replies;
    }

    private Reply mapReply(ResultSet resultSet) throws SQLException {
        Object parentValue = resultSet.getObject("parent_reply_id");
        Integer parentReplyId = parentValue == null ? null : ((Number) parentValue).intValue();

        return new Reply(resultSet.getInt("id"), resultSet.getInt("thread_id"), parentReplyId,
                resultSet.getInt("student_id"),
                resultSet.getString("content"), resultSet.getString("author_name"),
                resultSet.getTimestamp("created_at"));
    }
}
