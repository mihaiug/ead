package ro.ucv.inf.ead.jpa.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ro.ucv.inf.ead.jpa.exception.DuplicateRecordException;
import ro.ucv.inf.ead.jpa.exception.RecordNotFoundException;
import ro.ucv.inf.ead.jpa.model.Student;
import ro.ucv.inf.ead.jpa.repository.StudentRepository;

@Service("studentService")
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

  private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);

  private final StudentRepository studentRepository;

  // Constructor injection is preferred over field injection (@Autowired is implicit for a single constructor)
  public StudentServiceImpl(StudentRepository studentRepository) {
    this.studentRepository = studentRepository;
  }

  @Override
  public Student findStudent(Long id) {
    if (id == null) {
      throw new IllegalArgumentException("Student id cannot be null");
    }
    return studentRepository.findById(id).orElse(null);
  }

  @Override
  public Student findStudentByName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Student name cannot be null or blank");
    }
    return studentRepository.findByName(name);
  }

  @Override
  public List<Student> findAll() {
    return studentRepository.findAll();
  }

  @Override
  @Transactional
  public Student addStudent(Student student) {
    validateStudentData(student);

    // Check if a student with the same name already exists before persisting
    Student existingStudent = studentRepository.findByName(student.getName());
    if (existingStudent != null) {
      throw new DuplicateRecordException("Student with name '" + student.getName() + "' already exists");
    }

    logger.debug("Adding new student: {}", student.getName());
    return studentRepository.save(student);
  }

  @Override
  @Transactional
  public void updateStudent(Student student) {
    if (student == null || student.getId() == null) {
      throw new IllegalArgumentException("Student and student id cannot be null");
    }
    validateStudentData(student);

    Student existingStudent = studentRepository.findById(student.getId())
        .orElseThrow(() -> new RecordNotFoundException("Student with id " + student.getId() + " not found"));

    logger.debug("Updating student with id: {}", student.getId());
    // Update fields on the managed entity; Hibernate dirty checking automatically issues the SQL UPDATE on commit
    existingStudent.setName(student.getName());
    existingStudent.setFaculty(student.getFaculty());
    if (student.getAddress() != null) {
      existingStudent.setAddress(student.getAddress());
    }
  }

  @Override
  @Transactional
  public void deleteStudent(Long id) {
    if (id == null) {
      throw new IllegalArgumentException("Student id cannot be null");
    }

    Student existingStudent = studentRepository.findById(id)
        .orElseThrow(() -> new RecordNotFoundException("Student with id " + id + " not found"));

    logger.debug("Deleting student with id: {}", id);
    // Deleting the loaded entity avoids a second SELECT and ensures JPA cascade rules are properly triggered
    studentRepository.delete(existingStudent);
  }

  private void validateStudentData(Student student) {
    if (student == null) {
      throw new IllegalArgumentException("Student cannot be null");
    }
    if (student.getName() == null || student.getName().isBlank()) {
      throw new IllegalArgumentException("Name cannot be null or blank");
    }
    if (student.getFaculty() == null || student.getFaculty().isBlank()) {
      throw new IllegalArgumentException("Faculty cannot be null or blank");
    }
  }
}