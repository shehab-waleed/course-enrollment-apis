package com.student_management.demo.services;

import com.student_management.demo.DTOs.UserDetails;
import com.student_management.demo.entities.User;
import com.student_management.demo.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public Page<UserDetails> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        return userRepository.findAll(pageable)
                .map(UserDetails::of);
    }

    public UserDetails findById(Long id) {
        User user = userRepository.findById(id).orElse(null);

        return UserDetails.of(user);
    }
}
