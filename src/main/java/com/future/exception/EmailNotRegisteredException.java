package com.future.exception;

import org.springframework.security.core.AuthenticationException;

public class EmailNotRegisteredException extends AuthenticationException {
    public EmailNotRegisteredException(String message) {
        super(message);
    }
}