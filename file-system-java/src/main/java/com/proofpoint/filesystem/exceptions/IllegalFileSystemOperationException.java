package com.proofpoint.filesystem.exceptions;

public class IllegalFileSystemOperationException extends FileSystemException {
    public IllegalFileSystemOperationException(String message) {
        super(message);
    }
}
