package com.student_management.demo.exceptions;

public class CourseAlreadyExistsException extends ApiException {
    public CourseAlreadyExistsException() {
        super("Course already exists for this instructor");
    }
}
