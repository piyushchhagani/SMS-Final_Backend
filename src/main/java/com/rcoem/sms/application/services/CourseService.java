package com.rcoem.sms.application.services;

import com.rcoem.sms.application.dto.CourseDetails;

import java.util.List;

public interface CourseService {
    CourseDetails createCourse(CourseDetails courseDetails);
    CourseDetails getCourseById(String courseId);
    List<CourseDetails> getAllCourses();
    List<CourseDetails> getCoursesByDepartment(String department);
    List<CourseDetails> getCoursesByCreator(String createdBy);
    CourseDetails enrollStudent(String courseId, String studentId);
    CourseDetails removeStudent(String courseId, String studentId);
}

