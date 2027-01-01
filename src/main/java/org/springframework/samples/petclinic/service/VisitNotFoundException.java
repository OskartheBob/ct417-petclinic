package org.springframework.samples.petclinic.service;

public class VisitNotFoundException extends RuntimeException {

    public VisitNotFoundException(String message) {
        super(message);
    }
}
