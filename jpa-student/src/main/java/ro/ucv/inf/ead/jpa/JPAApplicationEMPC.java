package ro.ucv.inf.ead.jpa;

import org.hibernate.tool.schema.Action;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceConfiguration;
import ro.ucv.inf.ead.jpa.model.Address;
import ro.ucv.inf.ead.jpa.model.Course;
import ro.ucv.inf.ead.jpa.model.Phone;
import ro.ucv.inf.ead.jpa.model.Student;

public class JPAApplicationEMPC {

  public static void main(String[] args) {
    
    EntityManagerFactory emf = new PersistenceConfiguration("student-punit")
        .managedClass(Student.class)
        .managedClass(Address.class)
        .managedClass(Phone.class)
        .managedClass(Course.class)
        .property(PersistenceConfiguration.JDBC_URL,
                  "jdbc:mysql://localhost:3306/db_jpa_student?serverTimezone=UTC")
        .property(PersistenceConfiguration.JDBC_USER, "root")
        .property(PersistenceConfiguration.JDBC_PASSWORD, "")
        .property(PersistenceConfiguration.SCHEMAGEN_DATABASE_ACTION, Action.CREATE)
        .createEntityManagerFactory();
    
    EntityManager em = emf.createEntityManager();
    em.getTransaction().begin();
    // Perform finds, execute queries

    // Update entities
    em.getTransaction().commit();

    em.close();
    emf.close();
  }

}
