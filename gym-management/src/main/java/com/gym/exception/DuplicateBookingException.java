package com.gym.exception;

public class DuplicateBookingException extends RuntimeException {
    public DuplicateBookingException() {
        super();
    }
    
    public DuplicateBookingException(String message) {
        super(message);
    }
}