package com.example.studentmanagement.service;

import com.example.studentmanagement.exception.StudentNotFoundException;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public Student createStudent(Student student) {
        log.info("Creating student with email: {}", student.getEmail());
        Student saved = studentRepository.save(student);
        log.info("Student created with ID: {}", saved.getId());
        return saved;
    }

    @Override
    public List<Student> getAllStudents() {
        log.info("Fetching all students");
        List<Student> students = studentRepository.findAll();
        log.info("Total students found: {}", students.size());
        return students;
    }

    @Override
    public Student getStudentById(Integer id) {
        log.info("Fetching student with ID: {}", id);
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Override
    public Student updateStudent(Integer id, Student student) {
        log.info("Updating student with ID: {}", id);
        studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        Student updated = studentRepository.update(id, student);
        log.info("Student updated: {}", updated);
        return updated;
    }

    @Override
    public void deleteStudent(Integer id) {
        log.info("Deleting student with ID: {}", id);
        boolean deleted = studentRepository.deleteById(id);
        if (!deleted) {
            throw new StudentNotFoundException(id);
        }
        log.info("Student with ID {} deleted successfully", id);
    }
}