package com.svcet.campus.exceptions;

/**
 * CHECKED exception — thrown when reading or writing JSON data
 * files fails due to I/O errors, corrupted JSON, or missing files.
 *
 * CHECKED because file operations MUST be handled — callers
 * are forced to provide a fallback at compile time.
 *
 * OOP Concept: Custom Checked Exception, Inheritance (extends Exception)
 */
public class FileStorageException extends Exception {

    private final String fileName;

    /** Default constructor */
    public FileStorageException() {
        super("A file storage error occurred.");
        this.fileName = "unknown";
    }

    /** Parameterized constructor */
    public FileStorageException(String fileName, String reason) {
        super("Storage error in [" + fileName + "]: " + reason);
        this.fileName = fileName;
    }

    /** Constructor that wraps another throwable (cause chaining) */
    public FileStorageException(String fileName, String reason, Throwable cause) {
        super("Storage error in [" + fileName + "]: " + reason, cause);
        this.fileName = fileName;
    }

    public String getFileName() { return fileName; }
}