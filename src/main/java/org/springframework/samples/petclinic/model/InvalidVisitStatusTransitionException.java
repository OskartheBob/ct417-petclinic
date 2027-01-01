package org.springframework.samples.petclinic.model;

public class InvalidVisitStatusTransitionException extends RuntimeException {

    public InvalidVisitStatusTransitionException(String message) {
        super(message);
    }
}
