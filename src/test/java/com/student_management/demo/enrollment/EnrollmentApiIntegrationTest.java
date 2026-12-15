package com.student_management.demo.enrollment;

import com.fasterxml.jackson.databind.JsonNode;
import com.student_management.demo.entities.Course;
import com.student_management.demo.entities.User;
import com.student_management.demo.enums.CourseStatus;
import com.student_management.demo.enums.Role;
import com.student_management.demo.support.ApiIntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EnrollmentApiIntegrationTest extends ApiIntegrationTestSupport {

    @Test
    void studentEnrollsInPublishedCourse() throws Exception {
        User student = createUser("student", Role.STUDENT);
        Course course = createCourse(createInstructor(), CourseStatus.PUBLISHED, 2);

        mockMvc.perform(post("/api/courses/{id}/enrollments", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(student)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.userId").value(student.getId()))
                .andExpect(jsonPath("$.courseId").value(course.getId()))
                .andExpect(jsonPath("$.cancelledAt").doesNotExist());
    }

    @Test
    void studentCancelsOwnEnrollment() throws Exception {
        User student = createUser("student", Role.STUDENT);
        Course course = createCourse(createInstructor(), CourseStatus.PUBLISHED, 2);
        long enrollmentId = enroll(student, course);

        mockMvc.perform(delete("/api/enrollments/{id}", enrollmentId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.cancelledAt").exists());
    }

    @Test
    void repeatedCancellationReturnsCurrentCancelledState() throws Exception {
        User student = createUser("student", Role.STUDENT);
        Course course = createCourse(createInstructor(), CourseStatus.PUBLISHED, 2);
        long enrollmentId = enroll(student, course);

        MvcResult firstCancellation = mockMvc.perform(delete("/api/enrollments/{id}", enrollmentId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(student)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode firstResponse = objectMapper.readTree(firstCancellation.getResponse().getContentAsString());

        mockMvc.perform(delete("/api/enrollments/{id}", enrollmentId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.cancelledAt").value(firstResponse.get("cancelledAt").asText()));
    }

    @Test
    void studentCanReenrollAfterCancellation() throws Exception {
        User student = createUser("student", Role.STUDENT);
        Course course = createCourse(createInstructor(), CourseStatus.PUBLISHED, 2);
        long enrollmentId = enroll(student, course);
        cancelEnrollment(student, enrollmentId);

        mockMvc.perform(post("/api/courses/{id}/enrollments", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(student)))
                .andExpect(status().isCreated());
    }

    @Test
    void duplicateEnrollmentReturnsConflict() throws Exception {
        User student = createUser("student", Role.STUDENT);
        Course course = createCourse(createInstructor(), CourseStatus.PUBLISHED, 2);
        enroll(student, course);

        mockMvc.perform(post("/api/courses/{id}/enrollments", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(student)))
                .andExpect(status().isConflict());
    }

    @Test
    void capacityPreventsOverbooking() throws Exception {
        Course course = createCourse(createInstructor(), CourseStatus.PUBLISHED, 1);
        User first = createUser("first", Role.STUDENT);
        User second = createUser("second", Role.STUDENT);
        enroll(first, course);

        mockMvc.perform(post("/api/courses/{id}/enrollments", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(second)))
                .andExpect(status().isConflict());
    }

    @Test
    void nonOwnerCannotCancelEnrollment() throws Exception {
        User owner = createUser("owner", Role.STUDENT);
        User other = createUser("other", Role.STUDENT);
        Course course = createCourse(createInstructor(), CourseStatus.PUBLISHED, 2);
        long enrollmentId = enroll(owner, course);

        mockMvc.perform(delete("/api/enrollments/{id}", enrollmentId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(other)))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminCanCancelAnyEnrollment() throws Exception {
        User admin = createUser("admin", Role.ADMIN);
        User student = createUser("student", Role.STUDENT);
        Course course = createCourse(createInstructor(), CourseStatus.PUBLISHED, 2);
        long enrollmentId = enroll(student, course);

        mockMvc.perform(delete("/api/enrollments/{id}", enrollmentId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk());
    }

    @Test
    void archivedCourseRejectsEnrollment() throws Exception {
        User admin = createUser("admin", Role.ADMIN);
        User student = createUser("student", Role.STUDENT);
        Course course = createCourse(createInstructor(), CourseStatus.DRAFT, 2);

        mockMvc.perform(patch("/api/courses/{id}/archive", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/courses/{id}/enrollments", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(student)))
                .andExpect(status().isConflict());
    }
}
