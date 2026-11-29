package com.connect.hub.helpers;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String Message) {
        super(Message);
    }

    public ResourceNotFoundException() {
        super("Resource Not Found");
    }
}
