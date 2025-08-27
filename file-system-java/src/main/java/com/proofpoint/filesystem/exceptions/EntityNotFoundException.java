package com.proofpoint.filesystem.exceptions;

public class EntityNotFoundException extends FileSystemException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
