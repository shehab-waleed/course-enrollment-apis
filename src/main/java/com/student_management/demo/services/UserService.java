package com.student_management.demo.services;

import com.student_management.demo.DTOs.UserDetails;
import com.student_management.demo.exceptions.UserNotFoundException;
import com.student_management.demo.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<UserDetails> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        return userRepository.findAll(pageable)
                .map(UserDetails::of);
    }

    @Transactional(readOnly = true)
    public UserDetails findById(Long id) {
        return userRepository.findById(id)
                .map(UserDetails::of)
                .orElseThrow(UserNotFoundException::new);
    }
}
