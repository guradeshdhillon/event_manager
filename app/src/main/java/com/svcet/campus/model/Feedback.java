package com.svcet.campus.model;

/**
 * Represents post-event feedback submitted by a student.
 *
 * OOP Concepts: Class, Object, Encapsulation, Constructors
 */
public class Feedback {

    private String eventId;
    private String studentId;
    private int rating;       // 1 to 5 stars
    private String comment;

    // Default Constructor
    public Feedback() {
        this.eventId   = "";
        this.studentId = "";
        this.rating    = 0;
        this.comment   = "";
    }

    // Parameterized Constructor
    public Feedback(String eventId, String studentId,
                    int rating, String comment) {
        this.eventId   = eventId;
        this.studentId = studentId;
        this.rating    = Math.min(5, Math.max(1, rating)); // clamp 1-5
        this.comment   = comment;
    }

    // Copy Constructor
    public Feedback(Feedback other) {
        this.eventId   = other.eventId;
        this.studentId = other.studentId;
        this.rating    = other.rating;
        this.comment   = other.comment;
    }

    // ── Getters and Setters ────────────────────────────────────────────────
    public String getEventId()              { return eventId; }
    public void setEventId(String eventId)  { this.eventId = eventId; }

    public String getStudentId()            { return studentId; }
    public void setStudentId(String id)     { this.studentId = id; }

    public int getRating()                  { return rating; }
    public void setRating(int rating)       { this.rating = Math.min(5, Math.max(1, rating)); }

    public String getComment()              { return comment; }
    public void setComment(String comment)  { this.comment = comment; }
}