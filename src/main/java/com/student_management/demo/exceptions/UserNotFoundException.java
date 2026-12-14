package com.student_management.demo.exceptions;

public class UserNotFoundException extends ApiException {
    public UserNotFoundException() {
        super("User not found");
    }
}
