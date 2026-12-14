package com.student_management.demo.exceptions;

public class CourseCannotBeArchivedException extends ApiException {
    public CourseCannotBeArchivedException() {
        super("Course cannot be archived");
    }
}
