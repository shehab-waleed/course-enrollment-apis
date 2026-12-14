package com.student_management.demo.exceptions;

public class InstructorNotExistException extends ApiException {
    public InstructorNotExistException() {
        super("Instructor does not exist");
    }
}
