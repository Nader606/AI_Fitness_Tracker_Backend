package com.nader.fit.fitapp.exception;

public class ForbiddenException extends ApiException {
    public ForbiddenException(String message) {
        super("FORBIDDEN", message);
    }
}


