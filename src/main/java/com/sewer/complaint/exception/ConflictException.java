package com.sewer.complaint.exception;

/** The request is valid, but it clashes with the current data (HTTP 409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
