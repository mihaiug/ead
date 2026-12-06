package ro.ucv.inf.ead.jpa;

import java.util.List;
import java.util.Set;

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
    logger.info("Begin application");
    // try-with-resources automatically closes both EntityManagerFactory and EntityManager
    try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("student-punit");
         EntityManager em = emf.createEntityManager()) {

      try {
        logger.info("Adding entities - Begin Transaction");
        em.getTransaction().begin();

        Course course1 = new Course("Data Mining");
        em.persist(course1);
        logger.info("Added course: {}", course1);

        Course course2 = new Course("Object-Oriented Programming");
        em.persist(course2);
        logger.info("Added course: {}", course2);

        Address address1 = new Address();
        address1.setCity("Craiova");
        address1.setAddress("A.I. Cuza, 13");
        em.persist(address1);

        Student student1 = new Student("Mihai", "Computer Science");
        student1.setAddress(address1);

        // Use addCourse() helper method to synchronize both sides of the bidirectional associations
        // (adds course to student and student to course)
        student1.addCourse(course1);
        student1.addCourse(course2);

        em.persist(student1);
        logger.info("Added student: {} enrolled to courses {}", student1, student1.getCourses());

        Student student2 = new Student("Maria", "Informatics");

        student2.addCourse(course1);
        
        Phone phone2 = new Phone();
        phone2.setNumber("222222");
        phone2.setType("Home");

        // Use addPhone() helper method to Synchronizes both sides of the bidirectional association 
        // (adds phone2 to student2 and sets student2 on phone2)
        student2.addPhone(phone2);

        // CascadeType.ALL automatically persists the associated Phone entity when saving student2
        em.persist(student2);
        logger.info("Added student: {}", student2);

        em.getTransaction().commit();

        // Clear the Persistence Context so subsequent queries fetch fresh data from the database
        em.clear();
        logger.info("Entities committed and Persistence Context cleared");

      } catch (Exception e) {
        logger.error("Adding entities - Error: {}", e.getMessage(), e);
        // Check if the transaction is still open; if commit() has already failed,
        // Hibernate has automatically rolled back and marked the transaction as inactive.
        if (em.getTransaction().isActive()) {
          em.getTransaction().rollback();
        }
        return; // Clean exit allowing try-with-resources to automatically close resources
      }

      TypedQuery<Student> allStudentsQuery = em.createQuery("SELECT s FROM Student s", Student.class);
      List<Student> students = allStudentsQuery.getResultList();
      logger.info("List of all students: {}", students);

      // Find student with id 1 (entity enters the MANAGED state)
      Student s1 = em.find(Student.class, 1L);
      if (s1 != null) {
        logger.info("Found managed student: {}", s1);
      }

      // Find course with id 1 (c1.getStudents() will be lazily initialized within the active session)
      Course c1 = em.find(Course.class, 1L);
      if (c1 != null) {
        logger.info("Students who follow the course {}: {}", c1, c1.getStudents());
      }

      Course c2 = em.find(Course.class, 2L);
      if (c2 != null) {
        logger.info("Retrieved course {}", c2);

        // Detach c2 from the Persistence Context (simulating an object outside an active session)
        em.detach(c2);
        if (em.contains(c2)) {
          logger.info("The extracted course entity after detach() is MANAGED");
        } else {
          logger.info("The extracted course entity after detach() is DETACHED");
        }
        
        logger.info("Trying to obtain the list of students for detached course '{}'", c2.getName());
        try {
          Set<Student> studentsList = c2.getStudents();
          // Accessing size() forces Hibernate to initialize the LAZY collection, triggering LazyInitializationException
          int numberOfStudents = studentsList.size();
          logger.info("Course '{}' has {} enrolled student(s)", c2.getName(), numberOfStudents);
        } catch (RuntimeException e) {
          logger.error("Error occurred while obtaining the list of students for course '{}': {}", c2.getName(), e.getMessage());
        }

        // Modify the detached entity
        c2.setName("Software Engineering");

        // A transaction is required for merge() changes to be flushed/updated in the database
        try {
          em.getTransaction().begin();
          // merge() copies the detached state into a managed instance and returns the managed reference
          c2 = em.merge(c2);
          em.getTransaction().commit();

          if (em.contains(c2)) {
            logger.info("The course entity after merge() is MANAGED");
          } else {
            logger.info("The course entity after merge() is DETACHED");
          }
        } catch (Exception e) {
          logger.error("Error occurred while merging course '{}': {}", c2.getName(), e.getMessage(), e);
          if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
          }
        }
        
        // Because c2 is now managed again, its LAZY students collection can be initialized without LazyInitializationException
        logger.info("Trying to obtain the list of students for merged course '{}'", c2.getName());
        try {
          Set<Student> studentsList = c2.getStudents();
          int numberOfStudents = studentsList.size();
          logger.info("Course '{}' has {} enrolled student(s)", c2.getName(), numberOfStudents);
        } catch (RuntimeException e) {
          logger.error("Error occurred while obtaining the list of students for course '{}': {}", c2.getName(), e.getMessage());
        }
      }

      // Filter by city.
      TypedQuery<Student> cityQuery = em.createQuery(
          "SELECT s FROM Student s JOIN s.address a WHERE a.city = :city", Student.class);
      String city = "Craiova";
      cityQuery.setParameter("city", city);
      List<Student> studentsFromCity = cityQuery.getResultList();

      logger.info("Students from {}: {}", city, studentsFromCity);

    }

    logger.info("End application");
  }
}