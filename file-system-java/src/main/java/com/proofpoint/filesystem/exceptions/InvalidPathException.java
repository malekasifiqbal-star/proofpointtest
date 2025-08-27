package com.proofpoint.filesystem.exceptions;

public class InvalidPathException extends FileSystemException {
    public InvalidPathException(String message) {
        super(message);
    }
}
