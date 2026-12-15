package com.student_management.demo.services;

import com.student_management.demo.DTOs.CreateInstructorRequest;
import com.student_management.demo.DTOs.InstructorDetails;
import com.student_management.demo.entities.Instructor;
import com.student_management.demo.exceptions.EmailOrUsernameIsNotUnique;
import com.student_management.demo.exceptions.InstructorNotExistException;
import com.student_management.demo.repositories.InstructorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class InstructorService {
    private final InstructorRepository instructorRepository;

    @Transactional(readOnly = true)
    public Page<InstructorDetails> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        return instructorRepository.findAll(pageable)
                .map(InstructorDetails::of);
    }

    @Transactional(readOnly = true)
    public InstructorDetails findById(Long id) {
        return instructorRepository.findById(id)
                .map(InstructorDetails::of)
                .orElseThrow(InstructorNotExistException::new);
    }

    @Transactional
    public InstructorDetails create(CreateInstructorRequest createInstructorRequest) {
        String email = createInstructorRequest.email().toLowerCase(Locale.ROOT);

        if (instructorRepository.existsByEmailIgnoreCase(email))
        {
            throw new EmailOrUsernameIsNotUnique();
        }

        Instructor instructor = Instructor.builder()
                .fullName(createInstructorRequest.fullName())
                .email(email)
                .bio(createInstructorRequest.bio())
                .build();

        instructorRepository.saveAndFlush(instructor);

        return InstructorDetails.of(instructor);
    }
}
