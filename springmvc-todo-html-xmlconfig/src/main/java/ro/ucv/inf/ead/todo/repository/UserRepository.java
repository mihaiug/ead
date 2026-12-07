package ro.ucv.inf.ead.todo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ro.ucv.inf.ead.todo.model.User;

/**
 * Repository interface for {@link User} entities.
 * <p>
 * Extends {@link JpaRepository} to inherit standard CRUD, pagination, and sorting operations,
 * and {@link JpaSpecificationExecutor} to support dynamic, criteria-based queries.
 * Spring Data JPA automatically generates the concrete proxy implementation at runtime.
 */
@Repository("userRepository")
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

  /**
   * Finds a user by their exact name.
   * <p>
   * This is a <b>derived query method</b>: Spring Data JPA parses the method name
   * ({@code findByName}) and automatically translates it into the JPQL query:
   * {@code SELECT u FROM User u WHERE u.name = ?1}.
   *
   * @param name the exact name of the user to search for
   * @return the matching {@link User}, or {@code null} if no user is found
   */
  User findByName(String name);

  /**
   * Finds a user by their unique email address.
   * <p>
   * Uses Spring Data JPA's method-name query derivation ({@code findByEmail}) to generate:
   * {@code SELECT u FROM User u WHERE u.email = ?1}.
   *
   * @param email the email address to look up
   * @return the matching {@link User}, or {@code null} if no user is found
   */
  User findByEmail(String email);

  /**
   * Searches for users whose name or email matches the given SQL {@code LIKE} pattern.
   * <p>
   * Uses an explicit <b>JPQL (Jakarta Persistence Query Language)</b> query via {@link Query},
   * which operates on entity class and field names ({@code User}, {@code u.name}, {@code u.email})
   * rather than database table/column names. The {@link Param} annotation binds the method
   * argument to the named parameter {@code :searchTerm}.
   * <p>
   * <b>Note:</b> Wildcards (e.g., {@code "%" + keyword + "%"}) must be included in the
   * {@code searchTerm} argument by the caller.
   *
   * @param searchTerm the pattern to match against user names or emails (including {@code %} wildcards)
   * @return a list of matching {@link User} entities (empty list if none match)
   */
  @Query("SELECT u FROM User u WHERE u.name LIKE :searchTerm OR u.email LIKE :searchTerm")
  List<User> search(@Param("searchTerm") String searchTerm);
}