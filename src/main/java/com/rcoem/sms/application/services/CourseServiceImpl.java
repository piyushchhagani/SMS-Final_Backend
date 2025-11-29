package com.rcoem.sms.application.services;

import com.rcoem.sms.application.dto.CourseDetails;
import com.rcoem.sms.domain.entities.Course;
import com.rcoem.sms.domain.entities.StudentInfo;
import com.rcoem.sms.domain.repositories.CourseRepository;
import com.rcoem.sms.domain.repositories.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    CourseRepository courseRepository;

    @Autowired
    StudentRepository studentRepository;

    @Override
    @Transactional
    public CourseDetails createCourse(CourseDetails courseDetails) {
        // Check if course code already exists
        if (courseRepository.findByCode(courseDetails.getCode()).isPresent()) {
            throw new RuntimeException("Course code already exists");
        }

        String courseId = "COURSE" + UUID.randomUUID();
        Course course = Course.builder()
                .id(courseId)
                .name(courseDetails.getName())
                .code(courseDetails.getCode())
                .description(courseDetails.getDescription())
                .department(courseDetails.getDepartment())
                .createdBy(courseDetails.getCreatedBy())
                .enrolledStudents(new HashSet<>())
                .build();

        course = courseRepository.save(course);
        return toDto(course);
    }

    @Override
    public CourseDetails getCourseById(String courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        return toDto(course);
    }

    @Override
    public List<CourseDetails> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CourseDetails> getCoursesByDepartment(String department) {
        return courseRepository.findByDepartment(department).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CourseDetails> getCoursesByCreator(String createdBy) {
        return courseRepository.findByCreatedBy(createdBy).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CourseDetails enrollStudent(String courseId, String studentId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        StudentInfo student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        course.getEnrolledStudents().add(student);
        course = courseRepository.save(course);
        return toDto(course);
    }

    @Override
    @Transactional
    public CourseDetails removeStudent(String courseId, String studentId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        StudentInfo student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        course.getEnrolledStudents().remove(student);
        course = courseRepository.save(course);
        return toDto(course);
    }

    private CourseDetails toDto(Course course) {
        Set<String> studentIds = course.getEnrolledStudents().stream()
                .map(StudentInfo::getId)
                .collect(Collectors.toSet());

        return CourseDetails.builder()
                .id(course.getId())
                .name(course.getName())
                .code(course.getCode())
                .description(course.getDescription())
                .department(course.getDepartment())
                .createdBy(course.getCreatedBy())
                .enrolledStudentIds(studentIds)
                .build();
    }
}

