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

public class JPAApplicationRead {

  private static final Logger logger = LoggerFactory.getLogger(JPAApplicationRead.class);

  public static void main(String[] args) {
    // try-with-resources automatically closes both EntityManagerFactory and EntityManager
    try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("student-punit");
        EntityManager em = emf.createEntityManager()) {

      // Find a single student by primary key
      Student student = em.find(Student.class, 1L);
      if (student != null) {
        logger.info("Found: {}", student);
        // Lazy associations (phones and courses) are initialized on demand while the EntityManager is open
        logger.info("\tPhones: {}", student.getPhones());
        logger.info("\tCourses: {}", student.getCourses());
      } else {
        logger.warn("Student with id 1 not found");
      }

      //Retrieve all students using TypedQuery
      TypedQuery<Student> allStudentsQuery = em.createQuery("SELECT s FROM Student s", Student.class);
      List<Student> students = allStudentsQuery.getResultList();
      logger.info("List of all students: {}", students);

      // Find course with id 1
      Course c = em.find(Course.class, 1L);
      if (c != null) {
        // No em.refresh(c) is needed here: the Persistence Context is clean, so accessing c.getStudents()
        // automatically triggers a lazy SQL query to load the enrolled students from the database.
        logger.info("Students who follow the course {}: {}", c, c.getStudents());
      } else {
        logger.warn("Course with id 1 not found");
      }

      // Filter students by city using an INNER JOIN (since WHERE a.city = :city excludes null addresses anyway)
      TypedQuery<Student> cityQuery = em.createQuery("SELECT s FROM Student s JOIN s.address a WHERE a.city = :city",
          Student.class);
      cityQuery.setParameter("city", "Craiova");
      List<Student> studentsFromCity = cityQuery.getResultList();

      logger.info("Students from Craiova: {}", studentsFromCity);
    }

    logger.info("End application");
  }
}