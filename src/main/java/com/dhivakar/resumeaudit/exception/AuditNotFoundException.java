package com.dhivakar.resumeaudit.exception;

public class AuditNotFoundException extends RuntimeException {
    public AuditNotFoundException(String id) {
        super("No audit record found with id " + id);
    }
}
