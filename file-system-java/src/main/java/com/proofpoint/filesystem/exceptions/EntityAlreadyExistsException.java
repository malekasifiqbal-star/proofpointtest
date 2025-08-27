package com.proofpoint.filesystem.exceptions;

public class EntityAlreadyExistsException extends FileSystemException {
    public EntityAlreadyExistsException(String message) {
        super(message);
    }
}
