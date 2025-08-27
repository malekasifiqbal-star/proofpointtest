package com.proofpoint.filesystem.exceptions;

public class DuplicateNameException extends FileSystemException {
    public DuplicateNameException(String message) {
        super(message);
    }
}
