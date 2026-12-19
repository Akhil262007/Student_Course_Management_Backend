
package com.example.course.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.course.client.AuthClient;
import com.example.course.entity.Course;
import com.example.course.repository.CourseRepository;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private AuthClient authClient;

    public Course createCourse(Course course, String authorizationHeader) {

        validateInstructor(course.getInstructorId(), authorizationHeader);

        return courseRepository.save(course);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Course not found with ID: " + id));
    }

    public Course updateCourse(
            Long id,
            Course updatedCourse,
            String authorizationHeader) {

        Course existingCourse = getCourseById(id);

        validateInstructor(updatedCourse.getInstructorId(), authorizationHeader);

        existingCourse.setCourseName(updatedCourse.getCourseName());
        existingCourse.setCourseCode(updatedCourse.getCourseCode());
        existingCourse.setInstructorId(updatedCourse.getInstructorId());

        return courseRepository.save(existingCourse);
    }

    public void deleteCourse(Long id) {
        Course course = getCourseById(id);
        courseRepository.delete(course);
    }

    private void validateInstructor(
            Long instructorId,
            String authorizationHeader) {

        // Instructor assignment is optional
        if (instructorId == null) {
            return;
        }

        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new RuntimeException("Authorization token is required");
        }

        try {
            Boolean valid = authClient.validateInstructor(
                    instructorId, authorizationHeader);

            if (!Boolean.TRUE.equals(valid)) {
                throw new RuntimeException(
                        "Invalid instructor ID. Please enter an existing instructor ID.");
            }

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to validate instructor. Auth Service may be unavailable.", e);
        }
    }
    

public boolean hasAssignedCourses(Long instructorId) {
    return courseRepository.existsByInstructorId(instructorId);
}

}
