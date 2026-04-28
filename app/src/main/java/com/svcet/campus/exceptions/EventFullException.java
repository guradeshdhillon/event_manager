package com.svcet.campus.exceptions;

/**
 * Thrown when a student tries to register for an event
 * that has already reached its maximum capacity.
 *
 * This is an UNCHECKED exception (extends RuntimeException)
 * because capacity issues are programming/logic errors
 * that should be caught at the UI validation layer.
 *
 * OOP Concept: Custom Exception, Inheritance (extends RuntimeException)
 */
public class EventFullException extends RuntimeException {

    private final int maxCapacity;

    /** Default constructor */
    public EventFullException() {
        super("This event has reached maximum capacity.");
        this.maxCapacity = 0;
    }

    /** Parameterized constructor with capacity info */
    public EventFullException(int maxCapacity) {
        super("This event is full. Maximum capacity: " + maxCapacity);
        this.maxCapacity = maxCapacity;
    }

    /** Returns the max capacity of the full event */
    public int getMaxCapacity() {
        return maxCapacity;
    }
}