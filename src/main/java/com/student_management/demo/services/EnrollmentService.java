package com.student_management.demo.services;

import com.student_management.demo.DTOs.EnrollmentDetails;
import com.student_management.demo.entities.Course;
import com.student_management.demo.entities.Enrollment;
import com.student_management.demo.entities.User;
import com.student_management.demo.enums.EnrollmentStatus;
import com.student_management.demo.enums.Role;
import com.student_management.demo.exceptions.*;
import com.student_management.demo.repositories.CourseRepository;
import com.student_management.demo.repositories.EnrollmentRepository;
import com.student_management.demo.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Transactional
    public EnrollmentDetails enroll(Long courseId, Long userId) {
        Course course = courseRepository.findByIdForUpdate(courseId)
                .orElseThrow(() -> new CourseNotFoundException());

        User user = userRepository.findByIdAndRole(userId, Role.STUDENT)
                .orElseThrow(() -> new UserNotFoundException());

        if (enrollmentRepository.existsByUserIdAndCourseIdAndStatus(user.getId(), courseId, EnrollmentStatus.ACTIVE)) {
            throw new CourseCannotBeEnrolled();
        }

        if (reachedMaximumCapacity(course))
        {
            throw new CourseCapacityReachedException();
        }

        if (!course.isEnrollable())
        {
            throw new CourseCannotBeEnrolled();
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setUser(user);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setEnrolledAt(LocalDateTime.now());
        enrollmentRepository.save(enrollment);

        return EnrollmentDetails.of(enrollment);
    }

    @Transactional
    public EnrollmentDetails cancel(Long id, Long requesterId, Role requesterRole) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException());

        if (requesterRole != Role.ADMIN && !enrollment.getUser().getId().equals(requesterId)) {
            throw new EnrollmentNotFoundException();
        }

        if (enrollment.getStatus() == EnrollmentStatus.CANCELLED) {
            return EnrollmentDetails.of(enrollment);
        }

        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        enrollment.setCancelledAt(LocalDateTime.now());

        return EnrollmentDetails.of(enrollment);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDetails> findAllForUser(Long id) {
        User user = userRepository.findByIdAndRole(id, Role.STUDENT)
                .orElseThrow(() -> new UserNotFoundException());

        return enrollmentRepository.findAllByUserIdAndStatus(user.getId(), EnrollmentStatus.ACTIVE)
                .stream()
                .map(EnrollmentDetails::of)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDetails> findAllForCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException());

        return enrollmentRepository.findAllByCourseId(course.getId())
                .stream()
                .map(EnrollmentDetails::of)
                .toList();
    }

    private boolean reachedMaximumCapacity(Course course) {
        int currentActiveEnrollments =  enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.ACTIVE);

        return course.getCapacity() <= currentActiveEnrollments;
    }


}
