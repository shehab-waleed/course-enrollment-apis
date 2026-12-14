package com.student_management.demo.entities;

import com.student_management.demo.enums.Role;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    private String password;

    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private Role role;
}
