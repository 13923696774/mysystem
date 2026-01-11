package com.gym.exception;

public class TimeConflictException extends RuntimeException {
    public TimeConflictException() {
        super();
    }
    
    public TimeConflictException(String message) {
        super(message);
    }
}