
package com.example.course.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.course.entity.Course;
import com.example.course.service.CourseService;

@RestController
@RequestMapping("/courses")
@CrossOrigin(origins = "http://localhost:5173")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @PostMapping
    public ResponseEntity<Course> createCourse(
            @RequestBody Course course,
            @RequestHeader(value = "Authorization", required = false)
            String authorizationHeader) {

        return ResponseEntity.ok(
                courseService.createCourse(course, authorizationHeader));
    }

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(
            @PathVariable Long id,
            @RequestBody Course course,
            @RequestHeader(value = "Authorization", required = false)
            String authorizationHeader) {

        return ResponseEntity.ok(
                courseService.updateCourse(id, course, authorizationHeader));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok("Course deleted successfully");
    }
    

@GetMapping("/instructor/{id}/exists")
public ResponseEntity<Boolean> hasAssignedCourses(@PathVariable Long id) {
    return ResponseEntity.ok(courseService.hasAssignedCourses(id));
}

}
