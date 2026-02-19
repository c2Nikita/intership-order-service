package com.innowise.order.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException() {}

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(Throwable reason) {
        super(reason);
    }

    public NotFoundException(Throwable reason, String message) {
        super(message, reason);
    }
}
