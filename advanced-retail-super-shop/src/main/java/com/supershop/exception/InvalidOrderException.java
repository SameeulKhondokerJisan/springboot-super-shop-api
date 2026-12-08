package com.supershop.exception;

/** An order that can never be filled, such as a quantity below 1 (HTTP 400). */
public class InvalidOrderException extends RuntimeException {
    public InvalidOrderException(String message) {
        super(message);
    }
}
