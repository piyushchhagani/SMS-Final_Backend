package com.rcoem.sms.intefaces;

import com.rcoem.sms.application.dto.StudentDetails;
import com.rcoem.sms.application.services.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentsController {
    @Autowired
    StudentService studentService;

    @CrossOrigin(origins = "*")
    @GetMapping
    public List<StudentDetails> getStudents() {
        return studentService.getAllStudents();
    }

    @CrossOrigin(origins = "*")
    @GetMapping("/{id}")
    public ResponseEntity<StudentDetails> getStudentById(@PathVariable String id) {
        StudentDetails studentDetails = studentService.getStudentById(id);
        if (studentDetails == null) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(studentDetails);
        }
    }

    @CrossOrigin(origins = "*")
    @PostMapping
    public ResponseEntity<StudentDetails> addStudent(@RequestBody StudentDetails studentDetails) {
        StudentDetails insertedStudentDetails = studentService.createStudent(studentDetails);
        return ResponseEntity.created(URI.create("/students/" + insertedStudentDetails.getId())).body(insertedStudentDetails);
    }

    @CrossOrigin(origins = "*")
    @PostMapping("/{studentId}/add-points")
    public ResponseEntity<StudentDetails> addPoints(@PathVariable String studentId, @RequestBody Integer points) {
        try {
            StudentDetails updatedStudent = studentService.addPointsToStudent(studentId, points);
            return ResponseEntity.ok(updatedStudent);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

}
