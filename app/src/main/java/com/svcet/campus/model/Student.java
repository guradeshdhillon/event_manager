package com.svcet.campus.model;

/**
 * Concrete subclass of User representing a Student.
 *
 * OOP Concepts: Inheritance, Polymorphism, Constructors
 */
public class Student extends User {

    private String rollNo;   // e.g., "SVCET2023CS047"
    private int year;        // 1, 2, 3, or 4
    private int semester;    // 1 through 8

    // Default Constructor
    public Student() {
        super();
        setRole(ROLE_STUDENT);
        this.rollNo   = "";
        this.year     = 1;
        this.semester = 1;
    }

    // Parameterized Constructor
    public Student(String id, String name, String email,
                   String password, String rollNo,
                   int year, int semester) {
        super(id, name, email, password, ROLE_STUDENT);
        this.rollNo   = rollNo;
        this.year     = year;
        this.semester = semester;
    }

    // Copy Constructor
    public Student(Student other) {
        super(other);
        this.rollNo   = other.rollNo;
        this.year     = other.year;
        this.semester = other.semester;
    }

    @Override
    public String getRoleDisplayName() {
        return "Student — Year " + year + ", Sem " + semester;
    }

    // ── Getters and Setters ────────────────────────────────────────────────
    public String getRollNo()               { return rollNo; }
    public void setRollNo(String rollNo)    { this.rollNo = rollNo; }

    public int getYear()                    { return year; }
    public void setYear(int year)           { this.year = year; }

    public int getSemester()                { return semester; }
    public void setSemester(int semester)   { this.semester = semester; }
}