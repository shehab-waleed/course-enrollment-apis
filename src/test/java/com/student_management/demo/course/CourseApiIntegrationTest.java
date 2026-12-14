package com.student_management.demo.course;

import com.student_management.demo.entities.Course;
import com.student_management.demo.entities.Instructor;
import com.student_management.demo.entities.User;
import com.student_management.demo.enums.CourseStatus;
import com.student_management.demo.enums.Role;
import com.student_management.demo.support.ApiIntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CourseApiIntegrationTest extends ApiIntegrationTestSupport {

    @Test
    void studentCannotCreateCourse() throws Exception {
        User student = createUser("student", Role.STUDENT);
        Instructor instructor = createInstructor();
        String request = courseRequest("Blocked Course", BigDecimal.TEN, 5, instructor.getId());

        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, bearer(student))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentCannotCreateInstructor() throws Exception {
        User student = createUser("student", Role.STUDENT);

        mockMvc.perform(post("/api/instructors")
                        .header(HttpHeaders.AUTHORIZATION, bearer(student))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Blocked",
                                  "email": "blocked@example.com",
                                  "bio": "x"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentCannotListUsers() throws Exception {
        User student = createUser("student", Role.STUDENT);

        mockMvc.perform(get("/api/users")
                        .header(HttpHeaders.AUTHORIZATION, bearer(student)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreatesCourse() throws Exception {
        User admin = createUser("admin", Role.ADMIN);
        Instructor instructor = createInstructor();
        String title = "API Course " + UUID.randomUUID();

        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courseRequest(title, BigDecimal.TEN, 5, instructor.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.instructorId").isNumber());
    }

    @Test
    void adminUpdatesCourse() throws Exception {
        User admin = createUser("admin", Role.ADMIN);
        Instructor instructor = createInstructor();
        Course course = createCourse(instructor, CourseStatus.DRAFT, 5);
        String title = "Updated " + course.getTitle();

        mockMvc.perform(put("/api/courses/{id}", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courseRequest(title, BigDecimal.ONE, 7, instructor.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.capacity").value(7));
    }

    @Test
    void adminPublishesCourse() throws Exception {
        User admin = createUser("admin", Role.ADMIN);
        Course course = createCourse(createInstructor(), CourseStatus.DRAFT, 5);

        mockMvc.perform(patch("/api/courses/{id}/publish", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"));
    }

    @Test
    void updateBelowActiveEnrollmentIsRejected() throws Exception {
        User admin = createUser("admin", Role.ADMIN);
        Instructor instructor = createInstructor();
        Course course = createCourse(instructor, CourseStatus.PUBLISHED, 2);
        User first = createUser("first", Role.STUDENT);
        User second = createUser("second", Role.STUDENT);
        enroll(first, course);
        enroll(second, course);

        mockMvc.perform(put("/api/courses/{id}", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(courseRequest("Too Small", BigDecimal.TEN, 1, instructor.getId())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void archiveWithActiveEnrollmentIsRejected() throws Exception {
        User admin = createUser("admin", Role.ADMIN);
        User student = createUser("student", Role.STUDENT);
        Course course = createCourse(createInstructor(), CourseStatus.PUBLISHED, 2);
        enroll(student, course);

        mockMvc.perform(patch("/api/courses/{id}/archive", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidCourseRequestReturnsFieldErrors() throws Exception {
        User admin = createUser("admin", Role.ADMIN);

        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "description": "x",
                                  "price": -1,
                                  "capacity": 0,
                                  "instructorId": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.price").exists())
                .andExpect(jsonPath("$.errors.capacity").exists())
                .andExpect(jsonPath("$.errors.instructorId").exists());
    }
}
