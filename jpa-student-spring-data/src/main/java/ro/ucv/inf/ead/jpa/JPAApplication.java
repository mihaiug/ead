package ro.ucv.inf.ead.jpa;

import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import ro.ucv.inf.ead.jpa.config.JpaConfig;
import ro.ucv.inf.ead.jpa.model.Address;
import ro.ucv.inf.ead.jpa.model.Course;
import ro.ucv.inf.ead.jpa.model.Student;
import ro.ucv.inf.ead.jpa.service.CourseService;
import ro.ucv.inf.ead.jpa.service.StudentService;

public class JPAApplication {

  private static final Logger logger = LoggerFactory.getLogger(JPAApplication.class);

  public void process() {
    // try-with-resources ensures the Spring context and JDBC resources are properly closed on exit
    try (
        // ConfigurableApplicationContext appContext = new ClassPathXmlApplicationContext("jpaContext.xml");
        ConfigurableApplicationContext appContext = new AnnotationConfigApplicationContext(JpaConfig.class);
        ) {

      StudentService studentService = appContext.getBean(StudentService.class);
      CourseService courseService = appContext.getBean(CourseService.class);

      // Create and persist students (with OneToOne cascade for Address)
      Student s1 = new Student("Mihai", "Computer Science");

      Address address1 = new Address();
      address1.setCity("Craiova");
      address1.setAddress("A.I. Cuza, 13");
      s1.setAddress(address1);

      studentService.addStudent(s1);
      
      Student s2 = new Student("Maria", "Mathematics");
      studentService.addStudent(s2);
      
      logger.info("List of all students: {}", studentService.findAll());

      // Create and persist courses
      Course course1 = new Course("Data Mining");
      Course course2 = new Course("Object-Oriented Programming");

      courseService.addCourse(course1);
      courseService.addCourse(course2);

      // Enroll students into courses (ManyToMany relationship)
      courseService.enrollStudent(course1.getId(), s1.getId());
      courseService.enrollStudent(course1.getId(), s2.getId());
      courseService.enrollStudent(course2.getId(), s1.getId());

      // Search and update an existing student
      String studentName = "Maria";
      logger.info("Searching student with name: {}", studentName);
      Student student = studentService.findStudentByName(studentName);
      if (student != null) {
        logger.info("Found student: {}", student);

        student.setName("Madalina");
        student.setFaculty("Informatics");
        studentService.updateStudent(student);
      } else {
        logger.warn("Student not found with name: {}", studentName);
      }

      logger.info("Updated list of all students: {}", studentService.findAll());

      // Query enrolled students and test unenrollment
      Long courseId = course1.getId();
      Course course = courseService.findCourse(courseId);
      if (course != null) {
        logger.info("Found course with id {}: {}", courseId, course);
      } else {
        logger.warn("Course not found with id {}", courseId);
      }

      Set<Student> enrolledStudents = courseService.findEnrolledStudents(courseId);
      logger.info("Students enrolled in {}: {}", course, enrolledStudents);

      logger.info("Unenrolling student {} from course {}", s2, course);
      courseService.unenrollStudent(course1.getId(), s2.getId());

      logger.info("Students remaining in {}: {}", course, courseService.findEnrolledStudents(courseId));

      // Optional delete s1
      // studentService.deleteStudent(s1.getId());
    }
  }

  public static void main(String[] args) {
    JPAApplication app = new JPAApplication();
    app.process();
  }
}