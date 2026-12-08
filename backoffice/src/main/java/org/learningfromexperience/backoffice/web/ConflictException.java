package org.learningfromexperience.backoffice.web;

/** A request that cannot be done in the current state, for example an order for more than is in stock. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
