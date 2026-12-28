package edu.nwmissouri.isl.professorcase.kafka.util;

/**
 * An expected problem (such as a missing setting) with a message for the user.
 */
public class AppException extends RuntimeException {
    public AppException(String message) {
        super(message);
    }
}
