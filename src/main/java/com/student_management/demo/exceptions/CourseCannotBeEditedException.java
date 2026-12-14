package com.student_management.demo.exceptions;

public class CourseCannotBeEditedException extends ApiException {
    public CourseCannotBeEditedException() {
        super("Course cannot be edited");
    }
}
