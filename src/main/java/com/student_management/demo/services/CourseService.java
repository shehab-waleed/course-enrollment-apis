package com.student_management.demo.services;

import com.student_management.demo.DTOs.CourseDetails;
import com.student_management.demo.DTOs.CourseFilters;
import com.student_management.demo.DTOs.CreateCourseRequest;
import com.student_management.demo.DTOs.UpdateCourseRequest;
import com.student_management.demo.entities.Course;
import com.student_management.demo.entities.Instructor;
import com.student_management.demo.enums.CourseStatus;
import com.student_management.demo.enums.EnrollmentStatus;
import com.student_management.demo.exceptions.*;
import com.student_management.demo.repositories.CourseRepository;
import com.student_management.demo.repositories.EnrollmentRepository;
import com.student_management.demo.repositories.InstructorRepository;
import com.student_management.demo.repositories.specifications.CourseSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional(readOnly = true)
    public Page<CourseDetails> findAll(Pageable pageable, CourseFilters courseFilters) {
        Specification<Course> spec = Specification
                .where(CourseSpecification.hasTitle(courseFilters.keyword()))
                .and(CourseSpecification.hasInstructorId(courseFilters.instructorId()))
                .and(CourseSpecification.hasCourseStatus(courseFilters.status()));

        Page<Course> courses = courseRepository.findAll(spec, pageable);

        return courses.map(CourseDetails::of);
    }

    @Transactional
    public CourseDetails create(CreateCourseRequest createCourseRequest) {
        Instructor instructor = instructorRepository.findById(createCourseRequest.instructorId())
                .orElseThrow(InstructorNotExistException::new);

        boolean duplicateExists = courseRepository.existsByTitleAndInstructorId(
                createCourseRequest.title(),
                instructor.getId()
        );

        if (duplicateExists) {
            throw new CourseAlreadyExistsException();
        }

        Course course = courseRepository.save(
            Course.builder()
                .title(createCourseRequest.title())
                .description(createCourseRequest.description())
                .price(createCourseRequest.price())
                .capacity(createCourseRequest.capacity())
                .status(CourseStatus.DRAFT)
                .createdAt(LocalDateTime.now())
                .instructor(instructor)
                .build()
        );

        return CourseDetails.of(course);
    }

    @Transactional(readOnly = true)
    public List<CourseDetails> findForInstructor(Long id) {
        instructorRepository.findById(id)
                .orElseThrow(InstructorNotExistException::new);

        return courseRepository.findByInstructorId(id)
                .stream()
                .map(CourseDetails::of)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseDetails findById(Long id) {
        return courseRepository.findById(id)
                .map(CourseDetails::of)
                .orElseThrow(CourseNotFoundException::new);
    }

    @Transactional
    public CourseDetails update(Long courseId, UpdateCourseRequest updateCourseRequest) {
        Course course = courseRepository.findByIdForUpdate(courseId)
                .orElseThrow(CourseNotFoundException::new);
        int courseActiveEnrollmentsNumber = enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.ACTIVE);

        if (!course.isEditable()
                || updateCourseRequest.capacity() < courseActiveEnrollmentsNumber
                || updateCourseRequest.capacity() < 1
                || updateCourseRequest.title() == null
                || updateCourseRequest.title().isBlank()
                || updateCourseRequest.price() == null
                || updateCourseRequest.price().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new CourseCannotBeEditedException();
        }

        if (updateCourseRequest.instructorId() != null) {
            Instructor instructor = instructorRepository.findById(updateCourseRequest.instructorId())
                    .orElseThrow(InstructorNotExistException::new);

            course.setInstructor(instructor);
        }

        course.setTitle(updateCourseRequest.title());
        course.setDescription(updateCourseRequest.description());
        course.setCapacity(updateCourseRequest.capacity());
        course.setPrice(updateCourseRequest.price());

        courseRepository.save(course);

        return CourseDetails.of(course);
    }

    @Transactional
    public CourseDetails publish(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(CourseNotFoundException::new);

        if (! course.isPublishable())
        {
            throw new CourseCannotBePublished();
        }

        course.setStatus(CourseStatus.PUBLISHED);

        courseRepository.save(course);

        return CourseDetails.of(course);
    }

    @Transactional
    public CourseDetails archive(Long id) {
        Course course = courseRepository.findByIdForUpdate(id)
                .orElseThrow(CourseNotFoundException::new);

        boolean hasActiveEnrollment =  enrollmentRepository.existsByCourseIdAndStatus(course.getId(), EnrollmentStatus.ACTIVE);

        if ( course.isArchived() ||  hasActiveEnrollment )
        {
            throw new CourseCannotBeArchivedException();
        }

        course.setStatus(CourseStatus.ARCHIVED);

        courseRepository.save(course);

        return CourseDetails.of(course);
    }
}
