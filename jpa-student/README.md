# JPA Student Demo Application

This example demonstrates how to use **Jakarta Persistence (JPA 3.2)** with **Hibernate ORM 7** in a standalone Java SE application to implement basic CRUD operations and manage entity relationships on a relational database.

## Technology Stack

* **Java 17** (LTS)
* **Jakarta Persistence API 3.2.0** (`jakarta.persistence.*`)
* **Hibernate ORM 7.4.17.Final** (`hibernate-core`)
* **MySQL Connector/J 9.7.0** (`mysql-connector-j`)
* **SLF4J + Logback** for structured SQL and application logging
* **Maven** for dependency management and build automation

## Database Configuration

In order to run this application, you must create a MySQL database called `db_jpa_student`:

```sql
CREATE DATABASE db_jpa_student CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Optionally, you can create a dedicated database user to connect to the database. In this demo, we use the default `root` user without a password.

The database connection details and Hibernate 7 settings are configured in `src/main/resources/META-INF/persistence.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence version="3.2"
  xmlns="https://jakarta.ee/xml/ns/persistence"
  xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence
                      https://jakarta.ee/xml/ns/persistence/persistence_3_2.xsd">

  <!--
    Persistence Unit definition:
    - name: logical identifier passed to Persistence.createEntityManagerFactory("student-punit")
    - transaction-type="RESOURCE_LOCAL": transactions are managed manually via EntityTransaction
      in a standalone Java SE application (as opposed to JTA in a full Jakarta EE server).
  -->
  <persistence-unit name="student-punit" transaction-type="RESOURCE_LOCAL">

    <!-- JPA implementation provider (Hibernate ORM 7.x) -->
    <provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>

    <!--
      Managed @Entity classes:
      In standalone Java SE environments, Hibernate 7 requires entity classes
      to be explicitly listed here so they are registered in the persistence unit metamodel.
    -->
    <class>ro.ucv.inf.ead.jpa.model.Student</class>
    <class>ro.ucv.inf.ead.jpa.model.Address</class>
    <class>ro.ucv.inf.ead.jpa.model.Course</class>
    <class>ro.ucv.inf.ead.jpa.model.Phone</class>

    <properties>
      <!-- Standard Jakarta Persistence JDBC connection properties -->
      <!-- Note: '&' must be escaped as '&amp;' inside XML files -->
      <property name="jakarta.persistence.jdbc.url"
                value="jdbc:mysql://localhost:3306/db_jpa_student?serverTimezone=UTC&amp;useSSL=false&amp;allowPublicKeyRetrieval=true" />
      <property name="jakarta.persistence.jdbc.user" value="root" />
      <property name="jakarta.persistence.jdbc.password" value="" />
      <property name="jakarta.persistence.jdbc.driver" value="com.mysql.cj.jdbc.Driver" />

      <!-- Hibernate 7 specific properties -->
      <!-- Note: hibernate.dialect is automatically detected from the JDBC connection metadata -->
      <property name="hibernate.hbm2ddl.auto" value="update" />
      <property name="hibernate.format_sql" value="true" />
      <property name="hibernate.show_sql" value="false" />
      <property name="hibernate.connection.handling_mode" value="DELAYED_ACQUISITION_AND_HOLD" />
    </properties>
  </persistence-unit>

</persistence>
```

> **Note on Hibernate 7 & Java SE:** In standalone Java SE applications running on Hibernate 7, `<class>...</class>` entries must be declared explicitly in `persistence.xml` (or registered programmatically via JPA 3.2's `PersistenceConfiguration`) so that all `@Entity` classes are included in the persistence unit metamodel.

## Domain Model & Entity Relationships

The following image shows the database schema used in this application:

![Database Schema](db-schema.png "Student Database Schema")

A *student* has an *address* and one or more *phones*. Each *student* is enrolled in a set of *courses*.



All entities are located in `ro.ucv.inf.ead.jpa.model`:

1. **Student** $\leftrightarrow$ **Address (`@OneToOne`):**
   * Unidirectional association owned by `Student` via the `addressId` foreign key.
   * Configured with `cascade = CascadeType.ALL` so persisting, updating, or removing a `Student` cascades automatically to their `Address`.

2. **Student** $\leftrightarrow$ **Phone (`@OneToMany` / `@ManyToOne`):**
   * Bidirectional association where `Phone` holds the `studentId` foreign key (`@JoinColumn(name = "studentId")`).
   * `Student` provides helper methods (`addPhone(...)` / `removePhone(...)`) to keep both sides of the relationship synchronized in memory.

3. **Student** $\leftrightarrow$ **Course (`@ManyToMany`):**
   * Bidirectional association mapped through the `student_courses` join table.
   * Configured with `cascade = {CascadeType.PERSIST, CascadeType.MERGE}` (excluding `CascadeType.REMOVE` so deleting a student does not delete shared courses) and `FetchType.LAZY` by default.

## Key JPA Concepts Demonstrated (`JPAApplication.java`)

Because this application runs in a standalone Java SE environment (without an application server), resource and transaction lifecycles are managed explicitly:

1. **Bootstrapping JPA (`EntityManagerFactory`):**
   * Created once at application startup using `Persistence.createEntityManagerFactory("student-punit")` and closed cleanly on exit (`emf.close()`).
   * Alternatively, Jakarta Persistence 3.2 introduces `PersistenceConfiguration` to configure the persistence unit directly in Java code without `persistence.xml`.

2. **Persistence Context (`EntityManager`) & Manual Transactions (`EntityTransaction`):**
   * Each unit of work obtains an `EntityManager` (`emf.createEntityManager()`), begins a transaction (`em.getTransaction().begin()`), executes operations, and commits (`em.getTransaction().commit()`) — rolling back automatically if an exception occurs.

3. **Entity Lifecycle States:**
   * **Transient** $\rightarrow$ **Managed:** Saving new entities via `em.persist(student)`.
   * **Managed** $\rightarrow$ **Detached:** Closing the `EntityManager` detaches loaded entities.
   * **Detached** $\rightarrow$ **Managed:** Reattaching and updating modified entities via `em.merge(course)`.
   * **Managed** $\rightarrow$ **Removed:** Deleting entities via `em.remove(student)`.

4. **Type-Safe JPQL Queries (`TypedQuery`):**
   * Querying entities using `em.createQuery("SELECT s FROM Student s WHERE s.name = :name", Student.class)` and loading lazy collections on demand via `LEFT JOIN FETCH` or JPA `EntityGraph`.

## Building and Running the Application

1. **Start MySQL** and ensure the `db_jpa_student` database exists.
2. **Compile and run** using Maven:
   ```bash
   mvn clean compile exec:java
   ```
3. **Inspect the console output:**
   * Hibernate automatically creates or updates the tables (`students`, `addresses`, `phones`, `courses`, `student_courses`) based on `hibernate.hbm2ddl.auto`.
   * `JPAApplication` executes CRUD operations across all relationships and logs the SQL statements and query results via SLF4J/Logback.