package com.student_management.demo.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.student_management.demo.entities.Course;
import com.student_management.demo.entities.Instructor;
import com.student_management.demo.entities.User;
import com.student_management.demo.enums.CourseStatus;
import com.student_management.demo.enums.Role;
import com.student_management.demo.repositories.CourseRepository;
import com.student_management.demo.repositories.EnrollmentRepository;
import com.student_management.demo.repositories.InstructorRepository;
import com.student_management.demo.repositories.RefreshTokenRepository;
import com.student_management.demo.repositories.UserRepository;
import com.student_management.demo.services.JwtService;
import com.student_management.demo.services.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public abstract class ApiIntegrationTestSupport {

    protected static final String PASSWORD = "pass1234";
    protected static final String BEARER = "Bearer ";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected InstructorRepository instructorRepository;

    @Autowired
    protected CourseRepository courseRepository;

    @Autowired
    protected EnrollmentRepository enrollmentRepository;

    @Autowired
    protected RefreshTokenRepository refreshTokenRepository;

    @Autowired
    protected BCryptPasswordEncoder passwordEncoder;

    @Autowired
    protected JwtService jwtService;

    @Autowired
    protected RefreshTokenService refreshTokenService;

    protected final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void cleanDatabase() {
        refreshTokenRepository.deleteAll();
        enrollmentRepository.deleteAll();
        courseRepository.deleteAll();
        instructorRepository.deleteAll();
        userRepository.deleteAll();
    }

    protected User createUser(String username, Role role) {
        return userRepository.saveAndFlush(User.builder()
                .username(username)
                .email(username + "@example.com")
                .fullName(username)
                .password(passwordEncoder.encode(PASSWORD))
                .createdAt(LocalDateTime.now())
                .role(role)
                .build());
    }

    protected Instructor createInstructor() {
        return instructorRepository.saveAndFlush(Instructor.builder()
                .fullName("Ada Lovelace")
                .email("ada@example.com")
                .bio("Mathematician")
                .build());
    }

    protected Course createCourse(Instructor instructor, CourseStatus status, int capacity) {
        return courseRepository.saveAndFlush(Course.builder()
                .title("Course " + UUID.randomUUID())
                .description("Description")
                .price(BigDecimal.TEN)
                .capacity(capacity)
                .status(status)
                .createdAt(LocalDateTime.now())
                .instructor(instructor)
                .build());
    }

    protected String bearer(User user) {
        return BEARER + jwtService.generateToken(user.getUsername());
    }

    protected long enroll(User student, Course course) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/courses/{id}/enrollments", course.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(student)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id")
                .asLong();
    }

    protected JsonNode login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username,
                                "password", password
                        ))))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    protected String refresh(String refreshToken) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", refreshToken))))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("refreshToken")
                .asText();
    }

    protected void cancelEnrollment(User user, long enrollmentId) throws Exception {
        mockMvc.perform(delete("/api/enrollments/{id}", enrollmentId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(user)))
                .andExpect(status().isOk());
    }

    protected String courseRequest(String title, BigDecimal price, int capacity, Long instructorId) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "title", title,
                "description", "Description",
                "price", price,
                "capacity", capacity,
                "instructorId", instructorId
        ));
    }
}
