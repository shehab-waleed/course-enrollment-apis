package com.student_management.demo.exceptions;

public class AuthenticationException extends ApiException {
    public AuthenticationException(String message) {
        super(message);
    }
}
