package com.gym.exception;

public class CourseStartedException extends RuntimeException {
    public CourseStartedException() {
        super();
    }
    
    public CourseStartedException(String message) {
        super(message);
    }
}