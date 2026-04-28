package com.svcet.campus.model;

import com.svcet.campus.exceptions.AlreadyRegisteredException;
import com.svcet.campus.exceptions.EventFullException;
import com.svcet.campus.exceptions.RegistrationDeadlinePassedException;

/**
 * Interface that defines the registration contract for any event.
 *
 * Any class implementing Registrable MUST provide concrete
 * implementations of all three methods.
 *
 * OOP Concept: Interface, Abstraction, Polymorphism
 *
 * Note: Exceptions declared in interface method signatures
 * propagate to all implementing classes — this enforces
 * consistent exception handling across all event types.
 */
public interface Registrable {

    /**
     * Registers a student for this event.
     *
     * @param studentId the unique ID of the student
     * @return true if registration was successful
     * @throws EventFullException                  if max capacity is reached
     * @throws AlreadyRegisteredException          if student is already registered
     * @throws RegistrationDeadlinePassedException if deadline has passed
     */
    boolean registerStudent(String studentId)
            throws EventFullException,
            AlreadyRegisteredException,
            RegistrationDeadlinePassedException;

    /**
     * Cancels a student's registration for this event.
     *
     * @param studentId the unique ID of the student
     * @return true if cancellation was successful
     */
    boolean cancelRegistration(String studentId);

    /**
     * Checks whether registration is currently open for this event.
     *
     * @return true if the event is upcoming and not full
     */
    boolean isRegistrationOpen();
}