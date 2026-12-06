package ro.ucv.inf.ead.spring;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import ro.ucv.inf.ead.spring.config.ApplicationConfig;
import ro.ucv.inf.ead.spring.model.Student;
import ro.ucv.inf.ead.spring.service.StudentService;

public class Application {

  public void process(){
    /*
     * Initializes the Spring IoC container. Depending on the configuration strategy,
     * the container can be bootstrapped in three ways:
     *
     * - Java-based Configuration (Modern Standard):
     *   new AnnotationConfigApplicationContext(ApplicationConfig.class)
     *   Loads @Configuration classes, applies @ComponentScan and executes @Bean methods (if exists).
     *
     * - Annotation-only Package Scan (Zero-Config):
     *   new AnnotationConfigApplicationContext("ro.ucv.inf.ead.spring")
     *   Directly scans the specified package(s) for @Component, @Service, @Repository, etc.
     *
     * - XML / Hybrid Configuration (Legacy):
     *   new ClassPathXmlApplicationContext("applicationContext.xml")
     *   Reads bean definitions (and optional <context:component-scan>) from an XML file.
     */
    try (var appContext = new AnnotationConfigApplicationContext(ApplicationConfig.class)) { 
   
      StudentService studentService = appContext.getBean("studentService", StudentService.class);
  
      studentService.enrollStudent(new Student("Mihai", "Informatics"));
      studentService.enrollStudent(new Student("Maria", "Informatics"));
      
      System.out.println("All enrolled students: " + studentService.getAllEnrolledStudents());
    } // appContext.close() is called automatically here, triggering @PreDestroy
 }
 
  public static void main(String[] args) {
    Application app = new Application();
    app.process();  
  }

}
