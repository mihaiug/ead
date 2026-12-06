package ro.ucv.inf.ead.jpa;

import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import ro.ucv.inf.ead.jpa.config.JpaConfig;
import ro.ucv.inf.ead.jpa.exception.DuplicateRecordException;
import ro.ucv.inf.ead.jpa.exception.RecordNotFoundException;
import ro.ucv.inf.ead.jpa.model.Address;
import ro.ucv.inf.ead.jpa.model.Course;
import ro.ucv.inf.ead.jpa.model.Phone;
import ro.ucv.inf.ead.jpa.model.Student;
import ro.ucv.inf.ead.jpa.service.StudentService;

public class JPAApplication {

  private static final Logger logger = LoggerFactory.getLogger(JPAApplication.class);

  public void process() {
    // try-with-resources automatically closes the Spring ApplicationContext and EntityManagerFactory
    try (
       // ConfigurableApplicationContext appContext = new ClassPathXmlApplicationContext("jpaContext.xml")
          ConfigurableApplicationContext appContext = new AnnotationConfigApplicationContext(JpaConfig.class)
        
        ) {

      StudentService studentService = appContext.getBean("studentService", StudentService.class);

      // Create and persist students with bidirectional associations
      Student s1 = new Student("Mihai", "Computer Science");
      
      Course course1 = new Course("Data Mining");
      Course course2 = new Course("Object-Oriented Programming");
      
      // Use addCourse() helper method to synchronize both sides of the bidirectional associations
      // (adds course to student and student to course)
      s1.addCourse(course1);
      s1.addCourse(course2);
      
      studentService.addStudent(s1);
      
      Student s2 = new Student("Maria", "Mathematics");
      Course course3 = new Course("Databases"); // obiect nou (transient), nu course1 care este detached
      s2.addCourse(course3);
      
      // Note: Reusing course1 here would fail because course1 became DETACHED after addStudent(s1) committed its transaction.
      //s2.addCourse(course1);
      
      Phone phone = new Phone();
      phone.setNumber("0722123456");
      phone.setType("Mobile");
      s2.addPhone(phone);

      studentService.addStudent(s2);
      
      logger.info("List of all students after insert: {}", studentService.findAll());

      // Try to add a student with same name.
      try {
        Student s = new Student("Maria", "Physics");
        studentService.addStudent(s);
      } catch (DuplicateRecordException e) {
        logger.warn("Expected business validation error: {}", e.getMessage());
      }

      // Delete the first student
      studentService.deleteStudent(s1.getId());
      logger.info("Deleted student with id: {}", s1.getId());

      // Find and update the second student
      String studentName = "Maria";
      Student s3 = studentService.findStudentByName(studentName);
      if (s3 != null) {
        logger.info("Found student: {}", s3);
        
        try {
          // Note: s3 is detached here (the @Transactional service method has already returned).
          // Accessing lazy associations like s3.getCourses() or s3.getPhones() here would throw
          // LazyInitializationException unless loaded via JOIN FETCH in the repository.
          Set<Course> courses = s3.getCourses();
          
          // Accessing size() forces Hibernate to initialize the LAZY collection, triggering LazyInitializationException
          int numberOfCourses = courses.size();
          logger.info("Student '{}' is enrolled to  {} course(s)", s3.getName(), numberOfCourses);
          
        } catch (Throwable e) {
          logger.error("Expected error: {}", e.getMessage());
        }

        s3.setName("Madalina");
        s3.setFaculty("Law");

        Address address = new Address();
        address.setCity("Craiova");
        address.setAddress("A.I. Cuza, 13");
        s3.setAddress(address);

      

        studentService.updateStudent(s3);
        logger.info("Updated student: {}", studentService.findStudent(s3.getId()));
      } else {
        logger.warn("Student with name '{}' not found", studentName);
      }

      // 5. Demonstrate RecordNotFoundException handling on delete
      try {
        studentService.deleteStudent(999L);
      } catch (RecordNotFoundException e) {
        logger.warn("Expected not-found error: {}", e.getMessage());
      }

      logger.info("Final list of all students: {}", studentService.findAll());
    }
  }

  public static void main(String[] args) {
    JPAApplication app = new JPAApplication();
    app.process();
  }
}