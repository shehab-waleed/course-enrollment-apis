package com.student_management.demo.exceptions;

public class CourseCannotBePublished extends ApiException {
    public CourseCannotBePublished() {
        super("Course cannot be published");
    }
}
