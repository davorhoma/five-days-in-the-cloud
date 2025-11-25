package com.daysInTheCloud.canteen.service;

import com.daysInTheCloud.canteen.dto.CreateStudentDTO;
import com.daysInTheCloud.canteen.dto.StudentDTO;
import com.daysInTheCloud.canteen.model.Student;
import com.daysInTheCloud.canteen.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentDTO createStudent(CreateStudentDTO studentDTO) {
        Optional<Student> existing = studentRepository.findByEmail(studentDTO.getEmail());
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        Student student = Student.builder()
                .firstName(extractFirstName(studentDTO.getName()))
                .lastName(extractLastName(studentDTO.getName()))
                .email(studentDTO.getEmail())
                .isAdmin(studentDTO.isAdmin())
                .build();

        Student saved = studentRepository.save(student);
        return mapToDTO(saved);
    }

    public StudentDTO getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return mapToDTO(student);
    }

    private StudentDTO mapToDTO(Student student) {
        String fullName = student.getFirstName() + " " + student.getLastName();
        return StudentDTO.builder()
                .id(student.getId())
                .name(fullName)
                .email(student.getEmail())
                .admin(student.isAdmin())
                .build();
    }

    private String extractFirstName(String fullName) {
        String[] parts = fullName.split(" ", 2);
        return parts.length > 0 ? parts[0] : fullName;
    }

    private String extractLastName(String fullName) {
        String[] parts = fullName.split(" ", 2);
        return parts.length > 1 ? parts[1] : "";
    }

    public boolean isStudentAdmin(Long studentId) {
        return studentRepository.findById(studentId)
                .map(Student::isAdmin)
                .orElse(false);
    }
}
