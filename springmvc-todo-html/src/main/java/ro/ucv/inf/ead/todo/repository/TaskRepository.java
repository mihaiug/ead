package ro.ucv.inf.ead.todo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import ro.ucv.inf.ead.todo.model.Task;

/**
 * Repository interface for {@link Task} entities.
 * <p>
 * Extends {@link JpaRepository} to inherit standard CRUD, pagination, and sorting operations,
 * and {@link JpaSpecificationExecutor} to support dynamic, criteria-based filtering.
 * Spring Data JPA automatically generates the concrete proxy implementation at runtime.
 */
@Repository("taskRepository")
public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {

  /**
   * Retrieves all tasks assigned to a specific user, identified by their primary key.
   * <p>
   * This is a <b>derived query method</b> using Spring Data JPA's property-traversal syntax.
   * The underscore ({@code _}) explicitly instructs the query parser to navigate the
   * {@code @ManyToOne} association from {@code Task.user} to {@code User.id}, translating
   * the method into the JPQL query:
   * {@code SELECT t FROM Task t WHERE t.user.id = ?1}.
   * <p>
   * Using {@code findByUser_Id} avoids any naming ambiguity if the {@code Task} entity
   * also defines a direct field prefixed with {@code user}.
   *
   * @param userId the unique identifier ({@code id}) of the assigned {@link ro.ucv.inf.ead.todo.model.User}
   * @return a list of {@link Task} entities belonging to the specified user (empty list if none exist)
   */
  List<Task> findByUser_Id(Long userId);
}