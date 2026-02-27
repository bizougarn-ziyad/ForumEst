package com.university.forum.model;

/**
 * Represents an authenticated student.
 */
public class Student {

    private int id;
    private String cardId;
    private String fullName;
    private String firstName;
    private String lastName;
    private String schoolEmail;

    public Student() {
    }

    public Student(int id, String cardId, String fullName) {
        this.id = id;
        this.cardId = cardId;
        this.fullName = fullName;
    }

    public Student(int id, String cardId, String fullName, String firstName, String lastName, String schoolEmail) {
        this.id = id;
        this.cardId = cardId;
        this.fullName = fullName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.schoolEmail = schoolEmail;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCardId() {
        return cardId;
    }

    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getSchoolEmail() {
        return schoolEmail;
    }

    public void setSchoolEmail(String schoolEmail) {
        this.schoolEmail = schoolEmail;
    }
}
