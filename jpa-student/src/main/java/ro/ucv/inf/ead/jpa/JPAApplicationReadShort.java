package ro.ucv.inf.ead.jpa;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;

import ro.ucv.inf.ead.jpa.model.Course;
import ro.ucv.inf.ead.jpa.model.Student;

public class JPAApplicationReadShort {

private static final Logger logger = LoggerFactory.getLogger(JPAApplicationReadShort.class);

public static void main(String[] args) {
  // try-with-resources automatically closes both EntityManagerFactory and EntityManager
  try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("student-punit");
      EntityManager em = emf.createEntityManager()) {

    // Find a single student by primary key
    Student student = em.find(Student.class, 1L);
    if (student != null) {
      logger.info("Found: {}", student);
    }
    // Find course with id 1
    Course c = em.find(Course.class, 1L);
    if (c != null) {
      // Automatically triggers a lazy SQL query to load the enrolled students from the database.
      logger.info("Students who follow the course {}: {}", c, c.getStudents());
    } 


  // Retrieve all courses using TypedQuery (students collection remains LAZY)
  TypedQuery<Course> allCoursesQuery = em.createQuery("SELECT c FROM Course c", Course.class);
  List<Course> courses = allCoursesQuery.getResultList();

  logger.info("List of all courses:");
  for (Course course : courses) {
    // Accessing course.getStudents().size() forces Hibernate to execute a separate SELECT
    // on student_courses for each course => (N+1 queries)
    int numberOfStudents = course.getStudents().size();
    logger.info("\t Course '{}' has {} enrolled students", course.getName(), numberOfStudents);
  }

  // Retrieve all courses and eagerly fetch their enrolled students in a single SQL query
  // (LEFT JOIN FETCH avoids the N+1 select problem and still includes courses with 0 students)
  TypedQuery<Course> coursesWithStudentsQuery = em.createQuery("SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.students",
      Course.class);
  List<Course> allCoursesWithStudents = coursesWithStudentsQuery.getResultList();

  logger.info("List of all courses (with enrolled students):");
  for (Course course : allCoursesWithStudents) {
    // c.getStudents() is already initialized in memory — no extra SQL query is executed here
    int numberOfStudents = course.getStudents().size();
    logger.info("\t Course '{}' has {} enrolled students", course.getName(), numberOfStudents);
  }

  // Filter students by city using an INNER JOIN (since WHERE a.city = :city excludes null addresses anyway)
  TypedQuery<Student> cityQuery = em.createQuery("SELECT s FROM Student s JOIN s.address a WHERE a.city = :city",
      Student.class);
  cityQuery.setParameter("city", "Craiova");
  List<Student> studentsFromCity = cityQuery.getResultList();

  logger.info("Students from Craiova: {}", studentsFromCity);

  }
}
}