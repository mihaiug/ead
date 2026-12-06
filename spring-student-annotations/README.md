Student Enrollment System (using Java Annotations)
========================================================

In this example we show how to use the __Spring Framework__ to implement a simple application that manipulates students enrolled at a university.

More exactly, we show how can be used the _Repository Pattern_ and a _Service Layer_ to implement an application that provide the following operations:

* enroll a `Student`
* list all enrolled `Students`

 
Model
-----
The __entity__ or __model__ is represented by the `Student` class:
 
```java
public class Student {
  private Long id;
  private String name;
  private String faculty;
  
  public Student() {
  }
  
  public Long getId() {
    return id;
  }
  public void setId(Long id) {
    this.id = id;
  }
  public String getName() {
    return name;
  }
  public void setName(String name) {
    this.name = name;
  }
  public String getFaculty() {
    return faculty;
  }
  public void setFaculty(String faculty) {
    this.faculty = faculty;
  }
 
}
```

Repository
----------
A __Repository__ provides a conceptual set, so we can work with a simple object that implements an interface which acts like a collection, with more complex querying capability. 

In our case the `StudentRepository` interface provides two basic operations `findAll()` and `addStudent(Student student)`:

```java
public interface StudentRepository {

  List<Student> findAll();

  void addStudent(Student student);

}
``` 

An implementation of this interface that stores information in a simple list in memory is the following:

```java
@Repository("studentRepository")
public class StudentRepositoryImpl implements StudentRepository {

  private static final Logger logger = LoggerFactory.getLogger(StudentRepositoryImpl.class);

  private List<Student> students = new LinkedList<>();

  public StudentRepositoryImpl() {
    logger.debug("Create a {} object.", StudentRepositoryImpl.class.getName());
  }

  @Override
  public List<Student> findAll() {
    return students;
  }

  @Override
  public void addStudent(Student student) {
    students.add(student);
  }

  /**
   * Run after all properties are set on the bean.
   */
  @PostConstruct
  public void init() {
    logger.debug("Call StudentRepositoryImpl.init()");
    System.out.println("Call StudentRepositoryImpl.init()");
  }

   /**
   * Run when the bean is destroyed.
   */
  @PreDestroy
  public void shutdown() {
    logger.debug("Call StudentRepositoryImpl.shutdown()");
    System.out.println("Call StudentRepositoryImpl.shutdown()");
  }

}
```

Service
-------
The __Service Layer__ exposes business logic, which uses a __Repository__.
An example of a service:

```java
public interface StudentService {

  List<Student> getAllEnrolledStudents();
  void enrollStudent(Student student);

}
```

An implementation of this interface is the following:

```java
@Service("studentService")
public class StudentServiceImpl implements StudentService {
  
  private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);
  
  private final StudentRepository studentRepository;
  
  @Autowired
  public StudentServiceImpl(StudentRepository studentRepository) {
    System.out.println("Create StudentServiceImpl using constructor with args");
    this.studentRepository = studentRepository;
  }

  @Override
  public void enrollStudent(Student student) {
    logger.debug("Start enrolling user: {}", student);
    if (student.getName() == null) {
      throw new IllegalArgumentException("Name cannot be null");
    }

    if (student.getFaculty() == null) {
      throw new IllegalArgumentException("Faculty cannot be null");
    }
    studentRepository.addStudent(student);
    logger.info("User {} was enrolled with success", student);
  }

  @Override
  public List<Student> getAllEnrolledStudents() {
    return studentRepository.findAll();
  }
}
```
Spring beans configuration
--------------------------

To configure the Spring IoC container without XML, we define a Java configuration class (`ApplicationConfig`) annotated with `@Configuration` and `@ComponentScan`:

```java
package ro.ucv.inf.ead.spring.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;


@Configuration
@ComponentScan(basePackages = "ro.ucv.inf.ead.spring.repository, ro.ucv.inf.ead.spring.service")
public class ApplicationConfig {

}
```

Next, we bootstrap the container in the `Application` class using `AnnotationConfigApplicationContext` inside a try-with-resources block to ensure `@PreDestroy` callbacks are always executed upon shutdown:

```java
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
```
In older versions of Spring, annotation scanning was enabled via a Spring bean XML configuration file (`src/main/resources/applicationContext.xml`) loaded with `ClassPathXmlApplicationContext`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" 
	xmlns:context="http://www.springframework.org/schema/context"
	xsi:schemaLocation="http://www.springframework.org/schema/beans http://www.springframework.org/schema/beans/spring-beans.xsd
    http://www.springframework.org/schema/context http://www.springframework.org/schema/context/spring-context.xsd">
	
	<!-- Activates various annotations to be detected in bean classes -->
	<context:annotation-config />

	<!-- Scans the classpath for annotated components that will be auto-registered 
		as Spring beans. For example @Repository, @Service, @Controller. Make sure 
		to set the correct base-package -->
	<context:component-scan base-package="ro.ucv.inf.ead.spring.repository, ro.ucv.inf.ead.spring.service" />

</beans>
```
This variant, based on an XML configuration file, was used in older versions of Spring, currently it is recommended to use Java configuration classes and `properties` or `YAML` files.

Requirements
------------
In order to compile and run this application the following software are needed:

* JDK 17 + 
* [Apache Maven](https://maven.apache.org) or 
* [Spring Tool Suite](https://spring.io/tools)

Compile and Run
---------------
To compile and run the project using STS you must perform the following steps:

* Import the project:
 - `File -> Import -> Import Existing Maven Projects`
 -  Select the folder where is located the `spring-student-annotations` project (e.g. `d:\workspace\spring-student-annotations`)
* Run the project:
 - From the `Package Explorer` view select `ro.ucv.inf.ead.spring.Application` class from the `spring-student-annotations` project, right click and select `Run As -> Java Application`

 Alternatively, if you use Apache Maven the following commands must be executed:
``` bat
cd /d  d:\workspace\spring-student-annotations
mvn clean package
mvn exec:java
```  