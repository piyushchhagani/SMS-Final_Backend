package com.rcoem.sms.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDetails {
    String id;
    String name;
    String code;
    String description;
    String department;
    String createdBy;
    Set<String> enrolledStudentIds;
}

