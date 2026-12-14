package com.student_management.demo.exceptions;

public class CourseCannotBeEnrolled extends ApiException {
    public CourseCannotBeEnrolled() {
        super("Course cannot be enrolled");
    }
}
