package com.rcoem.sms.domain.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Data
@Entity(name = "course")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Course {
    @Id
    String id;
    
    @Column(nullable = false)
    String name;
    
    @Column(nullable = false)
    String code;
    
    String description;
    
    String department;
    
    @ManyToMany
    @JoinTable(
        name = "course_enrollment",
        joinColumns = @JoinColumn(name = "course_id"),
        inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    Set<StudentInfo> enrolledStudents;
    
    @Column(nullable = false)
    String createdBy; // userId of admin/teacher who created the course
}

