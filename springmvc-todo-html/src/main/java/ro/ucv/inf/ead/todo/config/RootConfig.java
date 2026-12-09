package ro.ucv.inf.ead.todo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;

/**
 * Root ApplicationContext configuration (services, security, JPA),
 * replacing applicationContext.xml.
 */
@Configuration
@Import(JpaConfig.class) // Includes persistence beans in the root context
@ComponentScan(
    basePackages = "ro.ucv.inf.ead.todo",
    // Exclude @Controller and WebMvcConfig; they belong to the child DispatcherServlet context
    excludeFilters = {
        @Filter(type = FilterType.ANNOTATION, value = Controller.class),
        @Filter(type = FilterType.ASSIGNABLE_TYPE, value = WebMvcConfig.class)
    }
)
public class RootConfig {

  /**
   * PasswordEncoder bean using BCrypt adaptive hashing algorithm for user passwords.
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}