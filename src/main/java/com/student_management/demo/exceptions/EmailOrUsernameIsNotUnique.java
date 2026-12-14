package com.student_management.demo.exceptions;

public class EmailOrUsernameIsNotUnique extends ApiException {
    public EmailOrUsernameIsNotUnique() {
        super("Email or username is not unique");
    }
}
