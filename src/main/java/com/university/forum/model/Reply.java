package com.university.forum.model;

import java.sql.Timestamp;

/**
 * Represents a reply/comment inside a thread.
 */
public class Reply {

    private int id;
    private int threadId;
    private Integer parentReplyId;
    private int studentId;
    private String content;
    private String authorName;
    private Timestamp createdAt;
    private int depth;

    public Reply() {
    }

    public Reply(int id, int threadId, Integer parentReplyId, int studentId, String content, String authorName,
            Timestamp createdAt) {
        this.id = id;
        this.threadId = threadId;
        this.parentReplyId = parentReplyId;
        this.studentId = studentId;
        this.content = content;
        this.authorName = authorName;
        this.createdAt = createdAt;
        this.depth = 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getThreadId() {
        return threadId;
    }

    public void setThreadId(int threadId) {
        this.threadId = threadId;
    }

    public Integer getParentReplyId() {
        return parentReplyId;
    }

    public void setParentReplyId(Integer parentReplyId) {
        this.parentReplyId = parentReplyId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }
}
