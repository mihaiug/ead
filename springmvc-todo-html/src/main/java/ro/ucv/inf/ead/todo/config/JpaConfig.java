package ro.ucv.inf.ead.todo.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import jakarta.persistence.EntityManagerFactory;

/**
 * Java-based Spring configuration for JPA / Hibernate, replacing jpaContext.xml.
 */
@Configuration
@EnableTransactionManagement // Enables Spring's @Transactional annotation support
@EnableJpaRepositories(basePackages = "ro.ucv.inf.ead.todo.repository") // Generates Spring Data JPA repository proxies
@PropertySource("classpath:application.properties") // Loads external DB & Hibernate settings
public class JpaConfig {

  /**
   * Configures the JDBC DataSource using values injected from application.properties.
   * Note: DriverManagerDataSource is for development only; use HikariCP in production.
   */
  @Bean
  public DataSource dataSource(
      @Value("${db.driver}") String driver,
      @Value("${db.url}") String url,
      @Value("${db.username}") String username,
      @Value("${db.password:}") String password) {

    DriverManagerDataSource dataSource = new DriverManagerDataSource();
    dataSource.setDriverClassName(driver);
    dataSource.setUrl(url);
    dataSource.setUsername(username);
    dataSource.setPassword(password);
    return dataSource;
  }

  /**
   * Configures the JPA EntityManagerFactory managed by Spring.
   * The bean name "entityManagerFactory" matches the default expected by @EnableJpaRepositories.
   */
  @Bean
  public LocalContainerEntityManagerFactoryBean entityManagerFactory(
      DataSource dataSource,
      @Value("${hibernate.hbm2ddl.auto:update}") String hbm2ddlAuto,
      @Value("${hibernate.show_sql:false}") boolean showSql,
      @Value("${hibernate.format_sql:true}") boolean formatSql,
      @Value("${hibernate.highlight_sql:true}") boolean highlightSql) {

    LocalContainerEntityManagerFactoryBean emFactory = new LocalContainerEntityManagerFactoryBean();
    emFactory.setPersistenceUnitName("todo-punit");
    emFactory.setDataSource(dataSource);
    // Automatically scans @Entity classes without needing a persistence.xml file
    emFactory.setPackagesToScan("ro.ucv.inf.ead.todo.model");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    // Keep false here and control SQL logging via hibernate.show_sql or Logback
    vendorAdapter.setShowSql(false);
    emFactory.setJpaVendorAdapter(vendorAdapter);

    // Hibernate 7 properties (SQL dialect is auto-detected from JDBC metadata)
    Map<String, Object> jpaProperties = new HashMap<>();
    jpaProperties.put("hibernate.hbm2ddl.auto", hbm2ddlAuto);
    jpaProperties.put("hibernate.show_sql", showSql);
    jpaProperties.put("hibernate.format_sql", formatSql);
    jpaProperties.put("hibernate.highlight_sql", highlightSql);
    emFactory.setJpaPropertyMap(jpaProperties);

    return emFactory;
  }

  /**
   * Configures the JPA Transaction Manager that binds the EntityManager to @Transactional boundaries.
   * The bean name "transactionManager" matches the default expected by @EnableJpaRepositories.
   */
  @Bean
  public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
    return new JpaTransactionManager(entityManagerFactory);
  }
}