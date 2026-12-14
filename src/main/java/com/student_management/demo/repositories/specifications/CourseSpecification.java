package com.student_management.demo.repositories.specifications;

import com.student_management.demo.entities.Course;
import com.student_management.demo.enums.CourseStatus;
import org.springframework.data.jpa.domain.Specification;

public final class CourseSpecification {
    private CourseSpecification() {
    }

    public static Specification<Course> hasInstructorId(Long id) {
        return (root, query, cb) ->
                id == null ? null :
                        cb.equal(root.get("instructor").get("id"), id);
    }

    public static Specification<Course> hasTitle(String title)
    {
        return (root, query, cb) ->
                title == null ? null : cb.like(root.get("title").as(String.class), "%" + title + "%");
    }

    public static Specification<Course> hasCourseStatus(CourseStatus status)
    {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }
}
