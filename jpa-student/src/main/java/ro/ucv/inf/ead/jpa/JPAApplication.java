package ro.ucv.inf.ead.jpa;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;

import ro.ucv.inf.ead.jpa.model.Address;
import ro.ucv.inf.ead.jpa.model.Course;
import ro.ucv.inf.ead.jpa.model.Phone;
import ro.ucv.inf.ead.jpa.model.Student;

public class JPAApplication {

  private static final Logger logger = LoggerFactory.getLogger(JPAApplication.class);

  public static void main(String[] args) {
    // try-with-resources automatically closes both EntityManagerFactory and EntityManager
    try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("student-punit");
         EntityManager em = emf.createEntityManager()) {

      try {
        logger.info("Adding students - Begin");
        em.getTransaction().begin();

        Course course1 = new Course("Data Mining");
        em.persist(course1);

        Course course2 = new Course("Object-Oriented Programming");
        em.persist(course2);

        Address address1 = new Address();
        address1.setCity("Craiova");
        address1.setAddress("A.I. Cuza, 13");
        em.persist(address1);

        Student student1 = new Student("Mihai", "Computer Science");
        student1.setAddress(address1);

        student1.addCourse(course1);
        student1.addCourse(course2);

        em.persist(student1);

        Student student2 = new Student("Maria", "Informatics");

        Phone phone = new Phone();
        phone.setNumber("222222");
        phone.setType("Home");

        // Synchronizes both sides of the bidirectional association (adds phone to student2 and sets student2 on phone)
        student2.addPhone(phone);

        // CascadeType.ALL automatically persists the associated Phone entity when saving student2
        em.persist(student2);

        em.getTransaction().commit();

        // Clear the Persistence Context so subsequent queries fetch fresh data from the database
        em.clear();
        logger.info("Adding students - End");

      } catch (Exception e) {
        logger.error("Adding students - Error: {}", e.getMessage(), e);
        // Check if the transaction is still open; if commit() has already failed,
        // Hibernate has automatically rolled back and marked the transaction as inactive.
        if (em.getTransaction().isActive()) {
          em.getTransaction().rollback();
        }
        return; // Clean exit allowing try-with-resources to automatically close resources
      }

      // Use TypedQuery for type safety (avoids unchecked casts)
      TypedQuery<Student> allStudentsQuery = em.createQuery("SELECT s FROM Student s", Student.class);
      List<Student> students = allStudentsQuery.getResultList();
      logger.info("List of all students: {}", students);

      // Find course with id 1 (c.getStudents() will be lazily initialized within the active session)
      Course c = em.find(Course.class, 1L);
      if (c != null) {
        logger.info("Students who follow the course {}: {}", c, c.getStudents());
      }

      // A standard JOIN (INNER JOIN) is sufficient here since we filter by a.city = :city
      TypedQuery<Student> cityQuery = em.createQuery(
          "SELECT s FROM Student s JOIN s.address a WHERE a.city = :city", Student.class);
      cityQuery.setParameter("city", "Craiova");
      List<Student> studentsFromCraiova = cityQuery.getResultList();

      logger.info("Students from Craiova: {}", studentsFromCraiova);
    }

    logger.info("End application");
  }
}