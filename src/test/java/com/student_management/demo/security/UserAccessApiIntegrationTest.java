package com.student_management.demo.security;

import com.student_management.demo.entities.User;
import com.student_management.demo.enums.Role;
import com.student_management.demo.support.ApiIntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserAccessApiIntegrationTest extends ApiIntegrationTestSupport {

    @Test
    void userCanReadOwnDetails() throws Exception {
        User user = createUser("user", Role.STUDENT);

        mockMvc.perform(get("/api/users/{id}", user.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(user)))
                .andExpect(status().isOk());
    }

    @Test
    void userCannotReadAnotherUser() throws Exception {
        User user = createUser("user", Role.STUDENT);
        User other = createUser("other", Role.STUDENT);

        mockMvc.perform(get("/api/users/{id}", other.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(user)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanReadAnyUser() throws Exception {
        User admin = createUser("admin", Role.ADMIN);
        User user = createUser("user", Role.STUDENT);

        mockMvc.perform(get("/api/users/{id}", user.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanListUsers() throws Exception {
        User admin = createUser("admin", Role.ADMIN);

        mockMvc.perform(get("/api/users")
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk());
    }

    @Test
    void invalidJwtReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer garbage"))
                .andExpect(status().isUnauthorized());
    }
}
