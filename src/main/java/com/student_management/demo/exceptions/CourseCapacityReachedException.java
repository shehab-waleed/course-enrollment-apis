package com.student_management.demo.exceptions;

public class CourseCapacityReachedException extends ApiException {
    public CourseCapacityReachedException() {
        super("Course capacity reached");
    }
}
