package com.student_management.demo.dto;

import com.student_management.demo.DTOs.CourseDetails;
import com.student_management.demo.DTOs.EnrollmentDetails;
import com.student_management.demo.DTOs.InstructorDetails;
import com.student_management.demo.DTOs.UserDetails;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DetailsFactoryTest {

    @Test
    void courseDetailsRejectsNullCourse() {
        assertThatThrownBy(() -> CourseDetails.of(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void instructorDetailsRejectsNullInstructor() {
        assertThatThrownBy(() -> InstructorDetails.of(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void userDetailsRejectsNullUser() {
        assertThatThrownBy(() -> UserDetails.of(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void enrollmentDetailsRejectsNullEnrollment() {
        assertThatThrownBy(() -> EnrollmentDetails.of(null))
                .isInstanceOf(NullPointerException.class);
    }
}
