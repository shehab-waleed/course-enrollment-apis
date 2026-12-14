package com.student_management.demo.exceptions;

public class EnrollmentNotFoundException extends ApiException {
    public EnrollmentNotFoundException() {
        super("Enrollment not found");
    }
}
