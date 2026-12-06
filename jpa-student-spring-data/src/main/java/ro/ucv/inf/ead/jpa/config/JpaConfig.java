package ro.ucv.inf.ead.jpa.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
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
 * Java-based Spring configuration replacing jpaContext.xml.
 */
@Configuration
@ComponentScan(basePackages = "ro.ucv.inf.ead.jpa")
@EnableJpaRepositories(basePackages = "ro.ucv.inf.ead.jpa.repository")
@EnableTransactionManagement
@PropertySource("classpath:application.properties")
public class JpaConfig {

  @Value("${db.driver}")
  private String dbDriver;

  @Value("${db.url}")
  private String dbUrl;

  @Value("${db.username}")
  private String dbUsername;

  @Value("${db.password}")
  private String dbPassword;

  @Value("${hibernate.hbm2ddl.auto}")
  private String hbm2ddlAuto;

  @Value("${hibernate.show_sql}")
  private String showSql;

  @Value("${hibernate.format_sql}")
  private String formatSql;

  @Value("${hibernate.highlight_sql}")
  private String highlightSql;

  /**
   * Configures the JDBC DataSource (for development/teaching only; use HikariCP in production).
   */
  @Bean
  public DataSource dataSource() {
    DriverManagerDataSource dataSource = new DriverManagerDataSource();
    dataSource.setDriverClassName(dbDriver);
    dataSource.setUrl(dbUrl);
    dataSource.setUsername(dbUsername);
    dataSource.setPassword(dbPassword);
    return dataSource;
  }

  /**
   * Configures the JPA EntityManagerFactory managed by Spring.
   * Note: The bean name "entityManagerFactory" matches the default expected by @EnableJpaRepositories.
   */
  @Bean
  public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
    LocalContainerEntityManagerFactoryBean emFactory = new LocalContainerEntityManagerFactoryBean();
    emFactory.setPersistenceUnitName("student-punit");
    emFactory.setDataSource(dataSource);
    // Scans @Entity classes directly without needing a separate persistence.xml file
    emFactory.setPackagesToScan("ro.ucv.inf.ead.jpa.model");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    // Keep showSql false here and control SQL output via hibernate.show_sql or Logback
    vendorAdapter.setShowSql(false);
    emFactory.setJpaVendorAdapter(vendorAdapter);

    // Hibernate 7 specific properties (dialect is auto-detected from JDBC metadata)
    Map<String, Object> jpaProperties = new HashMap<>();
    jpaProperties.put("hibernate.hbm2ddl.auto", hbm2ddlAuto);
    jpaProperties.put("hibernate.show_sql", showSql);
    jpaProperties.put("hibernate.format_sql", formatSql);
    jpaProperties.put("hibernate.highlight_sql", highlightSql);
    emFactory.setJpaPropertyMap(jpaProperties);

    return emFactory;
  }

  /**
   * Configures the JPA Transaction Manager for @Transactional support.
   * Note: The bean name "transactionManager" matches the default expected by @EnableJpaRepositories.
   */
  @Bean
  public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
    return new JpaTransactionManager(entityManagerFactory);
  }
}