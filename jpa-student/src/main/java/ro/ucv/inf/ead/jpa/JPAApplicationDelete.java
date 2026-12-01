package ro.ucv.inf.ead.jpa;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import ro.ucv.inf.ead.jpa.model.Student;

public class JPAApplicationDelete {

  private static final Logger logger = LoggerFactory.getLogger(JPAApplicationDelete.class);

  public static void main(String[] args) {
    // try-with-resources automatically closes both EntityManagerFactory and EntityManager
    try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("student-punit");
        EntityManager em = emf.createEntityManager()) {

      long id = 1L;
      Student student = em.find(Student.class, id);

      if (student != null) {
        logger.info("Found: {}", student);
        logger.info("\tPhones: {}", student.getPhones());
        logger.info("\tCourses: {}", student.getCourses());

        try {
          logger.info("Delete student - Begin");
          em.getTransaction().begin();

          // Removing the student will:
          // 1. Delete the associated Address and Phone records (due to CascadeType.ALL / orphanRemoval = true).
          // 2. Delete the join-table rows in 'student_courses', while keeping the Course records intact.
          em.remove(student);

          em.getTransaction().commit();
          logger.info("Delete student - End");

        } catch (Exception e) {
          logger.error("Delete student - Error: {}", e.getMessage(), e);
          // Check isActive() because Hibernate automatically rolls back if commit() fails
          if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
          }
        }
      } else {
        logger.warn("Student with id {} not found", id);
      }
    }
  }
}