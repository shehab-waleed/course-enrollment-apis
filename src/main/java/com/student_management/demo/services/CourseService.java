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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final InstructorService instructorService;
    private final EnrollmentRepository enrollmentRepository;

    public Page<CourseDetails> findAll(Pageable pageable, CourseFilters courseFilters) {
        Specification<Course> spec = Specification
                .where(CourseSpecification.hasTitle(courseFilters.keyword()))
                .and(CourseSpecification.hasInstructorId(courseFilters.instructorId()))
                .and(CourseSpecification.hasCourseStatus(courseFilters.status()));

        Page<Course> courses = courseRepository.findAll(spec, pageable);

        return courses.map(CourseDetails::of);
    }

    public CourseDetails create(CreateCourseRequest createCourseRequest) throws InstructorNotExistException, CourseAlreadyExistsException {
        if (! instructorService.existsById(createCourseRequest.instructorId()))
        {
            throw new InstructorNotExistException();
        }

        Instructor instructor = instructorRepository.findById(createCourseRequest.instructorId()).orElse(null);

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
                .instructor(instructor)
                .build()
        );

        return CourseDetails.of(course);
    }

    public List<CourseDetails> findForInstructor(Long id) throws InstructorNotExistException {
        if (! instructorService.existsById(id))
        {
            throw new InstructorNotExistException();
        }

        return courseRepository.findByInstructorId(id)
                .stream()
                .map(CourseDetails::of)
                .toList();
    }

    public CourseDetails findById(Long id) {
        return CourseDetails.of(
                courseRepository.findById(id).orElse(null)
        );
    }

    public CourseDetails update(int courseId, UpdateCourseRequest updateCourseRequest) throws CourseNotFoundException, CourseCannotBeEditied {
        Course course = courseRepository.findById((long) courseId)
                .orElseThrow(CourseNotFoundException::new);
        int courseActiveEnrollmentsNumber = enrollmentRepository.countByCourseIdAndStatus(course.getId(), EnrollmentStatus.ACTIVE);

        if (!course.isEditable() || updateCourseRequest.capacity() < courseActiveEnrollmentsNumber)
        {
            throw new CourseCannotBeEditied();
        }

        course.setTitle(updateCourseRequest.title());
        course.setDescription(updateCourseRequest.description());
        course.setCapacity(updateCourseRequest.capacity());
        course.setPrice(updateCourseRequest.price());

        courseRepository.save(course);

        return CourseDetails.of(course);
    }

    public CourseDetails publish(long id) throws CourseNotFoundException {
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

    public CourseDetails archive(long id) throws CourseCannotBeArchievedException, CourseNotFoundException {
        Course course = courseRepository.findById(id)
                .orElseThrow(CourseNotFoundException::new);

        boolean hasActiveEnrollment =  enrollmentRepository.existsByCourseIdAndStatus(course.getId(), EnrollmentStatus.ACTIVE);

        if ( course.isArchived() ||  hasActiveEnrollment )
        {
            throw new CourseCannotBeArchievedException();
        }

        course.setStatus(CourseStatus.ARCHIVED);

        courseRepository.save(course);

        return CourseDetails.of(course);
    }
}
