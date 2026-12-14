package com.student_management.demo.exceptions;

public class CourseNotFoundException extends ApiException {
    public CourseNotFoundException() {
        super("Course not found");
    }
}
