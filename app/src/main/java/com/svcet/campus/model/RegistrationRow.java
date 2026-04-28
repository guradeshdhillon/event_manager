package com.svcet.campus.model;

/**
 * A display-only helper class that combines a Registration record
 * with the associated Student's display info.
 *
 * Used by EventManagementFragment to build the registrations list
 * without exposing raw IDs to the UI layer.
 *
 * OOP Concepts: Class, Encapsulation, Constructors
 */
public class RegistrationRow {

    private final Registration registration;
    private final String studentName;
    private final String studentRollNo;

    /**
     * Parameterized constructor.
     *
     * @param registration the raw Registration record
     * @param studentName  resolved display name of the student
     * @param studentRollNo resolved roll number of the student
     */
    public RegistrationRow(Registration registration,
                           String studentName,
                           String studentRollNo) {
        this.registration  = registration;
        this.studentName   = studentName;
        this.studentRollNo = studentRollNo;
    }

    public Registration getRegistration() { return registration; }
    public String getStudentName()        { return studentName; }
    public String getStudentRollNo()      { return studentRollNo; }
}