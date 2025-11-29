package com.rcoem.sms.intefaces;

import com.rcoem.sms.application.dto.CourseDetails;
import com.rcoem.sms.application.services.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {
    @Autowired
    CourseService courseService;

    @CrossOrigin(origins = "*")
    @PostMapping
    public ResponseEntity<CourseDetails> createCourse(Authentication authentication, @RequestBody CourseDetails courseDetails) {
        try {
            courseDetails.setCreatedBy(authentication.getName());
            CourseDetails createdCourse = courseService.createCourse(courseDetails);
            return ResponseEntity.created(URI.create("/courses/" + createdCourse.getId())).body(createdCourse);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @CrossOrigin(origins = "*")
    @GetMapping
    public ResponseEntity<List<CourseDetails>> getAllCourses() {
        List<CourseDetails> courses = courseService.getAllCourses();
        return ResponseEntity.ok(courses);
    }

    @CrossOrigin(origins = "*")
    @GetMapping("/{courseId}")
    public ResponseEntity<CourseDetails> getCourseById(@PathVariable String courseId) {
        try {
            CourseDetails course = courseService.getCourseById(courseId);
            return ResponseEntity.ok(course);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @CrossOrigin(origins = "*")
    @GetMapping("/department/{department}")
    public ResponseEntity<List<CourseDetails>> getCoursesByDepartment(@PathVariable String department) {
        List<CourseDetails> courses = courseService.getCoursesByDepartment(department);
        return ResponseEntity.ok(courses);
    }

    @CrossOrigin(origins = "*")
    @GetMapping("/my-courses")
    public ResponseEntity<List<CourseDetails>> getMyCourses(Authentication authentication) {
        List<CourseDetails> courses = courseService.getCoursesByCreator(authentication.getName());
        return ResponseEntity.ok(courses);
    }

    @CrossOrigin(origins = "*")
    @PostMapping("/{courseId}/enroll/{studentId}")
    public ResponseEntity<CourseDetails> enrollStudent(@PathVariable String courseId, @PathVariable String studentId) {
        try {
            CourseDetails course = courseService.enrollStudent(courseId, studentId);
            return ResponseEntity.ok(course);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @CrossOrigin(origins = "*")
    @DeleteMapping("/{courseId}/enroll/{studentId}")
    public ResponseEntity<CourseDetails> removeStudent(@PathVariable String courseId, @PathVariable String studentId) {
        try {
            CourseDetails course = courseService.removeStudent(courseId, studentId);
            return ResponseEntity.ok(course);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

