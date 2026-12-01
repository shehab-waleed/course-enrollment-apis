package com.student_management.demo.services;

import com.student_management.demo.DTOs.CreateEnrollmentRequest;
import com.student_management.demo.DTOs.EnrollmentDetails;
import com.student_management.demo.entities.Course;
import com.student_management.demo.entities.Enrollment;
import com.student_management.demo.entities.Student;
import com.student_management.demo.enums.EnrollmentStatus;
import com.student_management.demo.exceptions.*;
import com.student_management.demo.repositories.CourseRepository;
import com.student_management.demo.repositories.EnrollmentRepository;
import com.student_management.demo.repositories.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EnrollmentService {
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Transactional
    public EnrollmentDetails enroll(Long courseId, CreateEnrollmentRequest createEnrollmentRequest) throws CourseNotFoundException, StudentNotFoundException, CourseCapacityReachedException, CourseCannotBeEnrolled {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException());

        Student student = studentRepository.findById(createEnrollmentRequest.studentId())
                .orElseThrow(() -> new StudentNotFoundException());

        if (enrollmentRepository.existsByStudentIdAndCourseIdAndStatus(student.getId(), courseId, EnrollmentStatus.ACTIVE)) {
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
        enrollment.setStudent(student);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setEnrolledAt(LocalDateTime.now());
        enrollmentRepository.save(enrollment);

        courseRepository.save(course);

        return EnrollmentDetails.of(enrollment);
    }

    @Transactional
    public EnrollmentDetails cancel(Long id) throws EnrollmentNotFoundException {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException());

        enrollment.setStatus(EnrollmentStatus.CANCELED);

        Course course = enrollment.getCourse();

        enrollmentRepository.save(enrollment);
        courseRepository.save(course);

        return EnrollmentDetails.of(enrollment);
    }

    public List<EnrollmentDetails> findAllForStudent(Long id) throws StudentNotFoundException {
        Student stuednt = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException());

        return enrollmentRepository.findAllByStudentIdAndStatus(stuednt.getId(), EnrollmentStatus.ACTIVE)
                .stream()
                .map(EnrollmentDetails::of)
                .toList();
    }

    public List<EnrollmentDetails> findAllForCourse(Long id) throws CourseNotFoundException {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException());

        return enrollmentRepository.findAllByCourseIdAndStatus(course.getId(), EnrollmentStatus.ACTIVE)
                .stream()
                .map(EnrollmentDetails::of)
                .toList();
    }

    private boolean reachedMaximumCapacity(Course course) {
        int currentActiveEnrollments =  enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.ACTIVE);

        return course.getCapacity() <= currentActiveEnrollments;
    }


}
