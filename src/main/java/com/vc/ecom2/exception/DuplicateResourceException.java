package com.vc.ecom2.exception;

/** Thrown when a unique value (email, phone number) is already used. Returned to the client as 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
