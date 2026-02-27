package com.university.forum.model;

import java.sql.Timestamp;

/**
 * Represents one discussion thread in a module.
 */
public class ForumThread {

    private int id;
    private int moduleId;
    private int studentId;
    private String title;
    private String content;
    private String authorName;
    private Timestamp createdAt;

    public ForumThread() {
    }

    public ForumThread(int id, int moduleId, int studentId, String title, String content, String authorName,
            Timestamp createdAt) {
        this.id = id;
        this.moduleId = moduleId;
        this.studentId = studentId;
        this.title = title;
        this.content = content;
        this.authorName = authorName;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getModuleId() {
        return moduleId;
    }

    public void setModuleId(int moduleId) {
        this.moduleId = moduleId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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
}
