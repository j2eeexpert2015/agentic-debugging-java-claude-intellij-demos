package org.learningfromexperience.backoffice.orders;

public class AuditUnavailableException extends RuntimeException {

    public AuditUnavailableException(String message) {
        super(message);
    }
}
