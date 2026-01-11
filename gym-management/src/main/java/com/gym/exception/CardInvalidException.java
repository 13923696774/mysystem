package com.gym.exception;

public class CardInvalidException extends RuntimeException {
    public CardInvalidException() {
        super();
    }
    
    public CardInvalidException(String message) {
        super(message);
    }
}