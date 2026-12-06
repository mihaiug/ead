# Spring JPA Student Demo Application

This example demonstrates how to integrate **Jakarta Persistence (JPA 3.2)** with **Spring Framework 7** and **Hibernate 7** to implement layered CRUD operations, manage entity lifecycles (`TRANSIENT`, `MANAGED`, `DETACHED`), and configure bidirectional relationships on a relational database.

---

## Technology Stack

* **Java 17** (LTS)
* **Spring Framework 7.0.11** (`spring-context`, `spring-orm`, `spring-tx`)
* **Jakarta Persistence API 3.2.0** (`jakarta.persistence.*`)
* **Hibernate ORM 7.4.17.Final** (`hibernate-core`)
* **MySQL Connector/J 9.7.0** (`mysql-connector-j`)
* **SLF4J + Logback** for structured SQL and application logging
* **Maven** for dependency management and build automation

---

## Database Configuration

In order to run this application, you must create a MySQL database called `db_jpa_student`:

```sql
CREATE DATABASE db_jpa_student CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Optionally, you can create a dedicated database user to connect to the database. In this demo, we use the default `root` user without a password.

### Option A: Modern Java Configuration (`application.properties` + `JpaConfig.java`) — *Default*

In modern Spring applications, connection properties are externalized in `src/main/resources/application.properties` and loaded by `JpaConfig`:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/db_jpa_student?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
db.username=root
db.password=

hibernate.hbm2ddl.auto=create
hibernate.show_sql=false
hibernate.format_sql=true
hibernate.highlight_sql=true
```

### Option B: Legacy XML Configuration (`src/main/resources/jpaContext.xml`)

For comparison, the project also retains the legacy XML configuration (`jpaContext.xml`), which can be activated in `JPAApplication` via `ClassPathXmlApplicationContext`:

```xml
<!-- Database connection details (for development/teaching only; use HikariCP in production) -->
<bean id="dataSource" class="org.springframework.jdbc.datasource.DriverManagerDataSource">
	<property name="driverClassName" value="com.mysql.cj.jdbc.Driver" />
	<property name="url" value="jdbc:mysql://localhost:3306/db_jpa_student?serverTimezone=UTC&amp;useSSL=false&amp;allowPublicKeyRetrieval=true" />
	<property name="username" value="root" />
	<property name="password" value="" />
</bean>
```

> **Why `serverTimezone=UTC`?** Specifying an explicit IANA timezone (such as `UTC` or `Europe/Bucharest`) prevents MySQL Connector/J timezone ambiguity exceptions and ensures consistent timestamp handling without Daylight Saving Time (DST) jumps.

---

## Project Architecture

The application follows a clean, layered enterprise architecture:

```text
src/main/java/ro/ucv/inf/ead/jpa/
├── JPAApplication.java                  # Main entry point demonstrating CRUD, detached states & lazy loading
├── config/
│   └── JpaConfig.java                   # Java-based Spring & JPA configuration (@Configuration)
├── exception/
│   ├── DuplicateRecordException.java    # Thrown when attempting to add a student with a duplicate name
│   └── RecordNotFoundException.java     # Thrown when updating or deleting a non-existent student ID
├── model/
│   ├── Student.java                     # Root entity (@OneToOne, @OneToMany, @ManyToMany)
│   ├── Address.java                     # Dependent entity in a unidirectional 1:1 relationship
│   ├── Phone.java                       # Child entity in a bidirectional 1:N relationship
│   └── Course.java                      # Associated entity in a bidirectional N:M relationship
├── repository/
│   ├── StudentRepository.java           # Persistence interface
│   └── StudentRepositoryImpl.java       # JPA EntityManager implementation (@Repository)
└── service/
    ├── StudentService.java              # Business logic contract
    └── StudentServiceImpl.java          # Transactional service layer (@Service, @Transactional)
```

---

## Domain Model & Entity Relationships

The following image shows the database schema generated and used by this application:

![Database Schema](db-schema.png "Student Database Schema")

A _student_ has an _address_ and one or more _phones_. Each _student_ can enroll in a set of _courses_. All JPA annotations use the **`jakarta.persistence.*`** namespace (required by Hibernate 7 and Jakarta Persistence 3.2).

1. **Student $\leftrightarrow$ Address (`@OneToOne`):**
   * Unidirectional association owned by `Student` via the `addressId` foreign key column (`@JoinColumn(name = "addressId")`).
   * Configured with `cascade = CascadeType.ALL` and `orphanRemoval = true`, so saving, updating, or deleting a `Student` automatically cascades to their `Address`.
2. **Student $\leftrightarrow$ Phone (`@OneToMany` / `@ManyToOne`):**
   * Bidirectional association where `Phone` is the owning side (`mappedBy = "student"` on `Student.phones`).
   * Configured with `cascade = CascadeType.ALL` and `orphanRemoval = true`.
   * `Student` provides `addPhone(Phone)` and `removePhone(Phone)` helper methods to keep both sides of the association synchronized in memory.
3. **Student $\leftrightarrow$ Course (`@ManyToMany`):**
   * Bidirectional association mapped through the `student_courses` join table (`studentId`, `courseId`), with `Student` as the owning side and `Course` as the inverse side (`mappedBy = "courses"`).
   * Configured with `cascade = {CascadeType.PERSIST, CascadeType.MERGE}` — **omitting `CascadeType.REMOVE`** so deleting a student removes only the join table entries without deleting shared courses.
   * `Student` provides `addCourse(Course)` and `removeCourse(Course)` helper methods to keep the in-memory object graph consistent.

---

## Persistence & Service Layers

### Repository Layer (`StudentRepositoryImpl`)
* Annotated with `@Repository("studentRepository")`.
* Injects a thread-safe, container-managed `EntityManager` via `@PersistenceContext`.
* Uses `TypedQuery<Student>` for type-safe JPQL queries (`findByName`, `findAll`).
* Distinguishes between new and detached entities in `save(Student)`:
  * Calls `em.persist(student)` followed by `em.flush()` when `student.getId() == null` so the generated primary key is immediately available.
  * Calls `em.merge(student)` when `student.getId() != null` to re-attach and update detached entities.

### Service Layer (`StudentServiceImpl`)
* Annotated with `@Service("studentService")` and class-level `@Transactional(readOnly = true)` to optimize read queries by disabling Hibernate dirty checking.
* Write operations (`addStudent`, `updateStudent`, `deleteStudent`) override this with read-write `@Transactional` boundaries.
* Uses **constructor injection** for `StudentRepository` and enforces input validation alongside business rules (`DuplicateRecordException` on duplicate student names, `RecordNotFoundException` on missing IDs).

---

## Key JPA Concepts Demonstrated in `JPAApplication`

1. **Detached Entities Across Transaction Boundaries:**
   * In Spring, each `@Transactional` service method runs in its own persistence context. Once `studentService.addStudent(s1)` commits, `s1` and its associated `Course` instances become **`DETACHED`**.
   * Passing a detached `Course` inside a new transient `Student` to `em.persist()` would throw `PersistentObjectException: Detached entity passed to persist`. Therefore, new transient `Course` instances are created when persisting `s2` via `persist()`.
2. **Lazy Loading & `LazyInitializationException`:**
   * `@OneToMany` (`phones`) and `@ManyToMany` (`courses`) default to `FetchType.LAZY`.
   * When `s3` is returned from `studentService.findStudentByName("Maria")`, the transaction has already closed. Calling `s3.getCourses().size()` outside the transaction triggers a `LazyInitializationException`, which is caught and logged in `JPAApplication`.
   * To preload lazy associations within the query, `StudentRepositoryImpl.findByName` includes a commented `LEFT JOIN FETCH s.courses` query variant (without `setMaxResults(1)`, which would otherwise truncate collection rows in SQL):
     ```java
     TypedQuery<Student> query = em.createQuery(
         "SELECT s FROM Student s LEFT JOIN FETCH s.courses WHERE s.name = :name",
         Student.class);
     ```
3. **Updating Detached Entities (`merge`):**
   * Modifying `s3` (name, faculty, and attaching a new `Address`) outside a transaction and passing it to `studentService.updateStudent(s3)` invokes `em.merge(student)` inside a read-write transaction, persisting all changes to MySQL.

---

## Building and Running the Application

1. **Start MySQL** and ensure the `db_jpa_student` database exists.
2. **Compile and run** using Maven:
   ```bash
   mvn clean compile exec:java
   ```
3. **Inspect the console output:**
   * Hibernate automatically creates the tables (`students`, `addresses`, `phones`, `courses`, `student_courses`) on startup (`hibernate.hbm2ddl.auto=create`).
   * `JPAApplication` executes a complete lifecycle: inserting students with courses and phones, validating duplicate prevention, deleting a student without removing shared courses, demonstrating `LazyInitializationException` on a detached entity, updating a student with a new address via `merge()`, and handling `RecordNotFoundException`.