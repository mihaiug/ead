package ro.ucv.inf.ead.jpa.repository;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import ro.ucv.inf.ead.jpa.model.Student;

@Repository("studentRepository")
public class StudentRepositoryImpl implements StudentRepository {

  private static final Logger logger = LoggerFactory.getLogger(StudentRepositoryImpl.class);

  @PersistenceContext
  private EntityManager em;

  public StudentRepositoryImpl() {
    logger.debug("Created StudentRepositoryImpl instance");
  }

  @Override
  public Student findOne(Long id) {
    if (id == null) {
      return null;
    }
    return em.find(Student.class, id);
  }

  @Override
  public Student findByName(String name) {
    TypedQuery<Student> query = em.createQuery("SELECT s FROM Student s WHERE s.name = :name", Student.class);
    //TypedQuery<Student> query = em.createQuery("SELECT s FROM Student s LEFT JOIN FETCH s.courses WHERE s.name = :name", Student.class);
  
    query.setParameter("name", name);
    
    List<Student> students = query.getResultList();
    return students.isEmpty() ? null : students.get(0);
  }

  @Override
  public List<Student> findAll() {
    TypedQuery<Student> query = em.createQuery("SELECT s FROM Student s", Student.class);
    return query.getResultList();
  }

  @Override
  public Student save(Student student) {
    if (student.getId() == null) {
      em.persist(student);
      // Flush forces immediate SQL INSERT execution so the generated ID is available right away
      em.flush();
    } else {
      student = em.merge(student);
    }
    return student;
  }

  @Override
  public void delete(Long id) {
    if (id == null) {
      return;
    }
    Student student = em.find(Student.class, id);
    if (student != null) {
      em.remove(student);
    } else {
      logger.warn("Cannot delete: Student with id {} not found", id);
    }
  }
}