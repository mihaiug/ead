package ro.ucv.inf.ead.jpa;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import ro.ucv.inf.ead.jpa.model.Address;
import ro.ucv.inf.ead.jpa.model.Course;
import ro.ucv.inf.ead.jpa.model.Phone;
import ro.ucv.inf.ead.jpa.model.Student;

public class JPAApplicationAdd {

  private static final Logger logger = LoggerFactory.getLogger(JPAApplicationAdd.class);

  public static void main(String[] args) {
    // try-with-resources automatically closes both EntityManagerFactory and EntityManager
    try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("student-punit");
        EntityManager em = emf.createEntityManager()) {

      try {
        logger.info("Adding students - Begin Transaction");
        em.getTransaction().begin();

        Student student = new Student("Mihai", "Computer Science");

        Address address = new Address();
        address.setCity("Craiova");
        address.setAddress("A.I. Cuza, 13");
        // CascadeType.ALL on Student.address automatically persists the Address entity
        student.setAddress(address);

        // Persist courses explicitly (ManyToMany only cascades PERSIST and MERGE, which also works via student)
        Course course1 = new Course("Data Mining");
        em.persist(course1);

        Course course2 = new Course("Object-Oriented Programming");
        em.persist(course2);

        // Use helper methods to synchronize both sides of the bidirectional associations
        student.addCourse(course1);
        student.addCourse(course2);

        Phone phone1 = new Phone();
        phone1.setNumber("2222221");
        phone1.setType("Vodafone");
        // CascadeType.ALL on Student.phones automatically persists phone1
        student.addPhone(phone1);

        em.persist(student);
        em.getTransaction().commit();
        logger.info("Adding students - End Transaction");

      } catch (Exception e) {
        logger.error("Adding students - Rollback. Error: {}", e.getMessage(), e);
        // Check isActive() because Hibernate automatically rolls back if commit() fails
        if (em.getTransaction().isActive()) {
          em.getTransaction().rollback();
        }
      }
    }
  }
}