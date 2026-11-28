package com.vc.ecom2.exception;

/** Thrown when a record with the given id does not exist. Returned to the client as 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found with id: " + id);
    }
}
