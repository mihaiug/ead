# ToDo List - Spring Boot Web Application

> **Spring Boot Auto-Configuration & Convention-over-Configuration:**
>
> This project migrates the classic Spring MVC JavaConfig application (`WebAppInitializer`, `RootConfig`, `JpaConfig`, `WebMvcConfig`) to **Spring Boot** (`@SpringBootApplication` + `SpringBootServletInitializer`), leveraging auto-configuration, HikariCP connection pooling, embedded Tomcat, and externalized properties (`application.properties`).

## Application Description

In this example, we implement a full-stack web application that manages a list of tasks assigned to users, demonstrating a layered Spring Boot architecture (**Controller → Service → Repository → Database**).

### Functional Requirements

1. **Users Management:** List all users, add a new user, edit user details (preserving the existing password if left blank), delete a user (protected against foreign key violations if tasks are assigned), and view tasks filtered by a specific user.
2. **Tasks Management:** List all tasks, filter tasks by assigned user, add a new task, edit an existing task (including status updates), and delete a task.
3. **Centralized Error Handling:** Global exception interception via `@ControllerAdvice` (`GlobalExceptionHandler`), mapping domain exceptions (`RecordNotFoundException`, `DuplicateRecordException`) and unexpected server errors to appropriate HTTP status codes (`404`, `409`, `500`) and a custom JSP error view (`error.jsp`).

*(Note: This version uses `PasswordEncoder` (`BCryptPasswordEncoder`) for secure password hashing, while full form-based authentication/authorization can be layered on top using Spring Security.)*

### Database & Schema Domain Model

The following diagram illustrates the relational database schema (`users` and `tasks` tables with a one-to-many foreign key relationship):

![Database Schema](db-todo-schema.png "ToDo Database Schema")

Each **Task** is associated with a **User** and is defined by the following attributes:

* **Task Name** – a short title/summary of the task;
* **Task Due Date** – the target completion date (`java.time.LocalDate`, formatted as `dd-MM-yyyy`);
* **Task Description** – detailed notes about the task;
* **Task Status** – lifecycle state represented by an enum with the following values:
  * `NOT_STARTED` (*Not started*)
  * `IN_PROGRESS` (*In progress*)
  * `COMPLETED` (*Completed*)
* **Assigned User** – the user responsible for completing the task (`@ManyToOne` relationship).

Each **User** is characterized by the following attributes:

* **Name** – the user's full name;
* **Email** – the user's unique email address;
* **Password** – the user's password (hashed using Spring Security's `BCryptPasswordEncoder` before persistence).

## Technologies Used

* **Java:** JDK 17+ (JDK 21 / 25 compatible)
* **Spring Boot:** Spring Boot 4.x (`spring-boot-starter-parent`)
* **Jakarta EE:** Jakarta EE 11 (Servlet 6.1, Jakarta Persistence 3.2, Jakarta Validation 3.1, Jakarta Tags / JSTL 3.0)
* **Spring Framework & Data:** Spring MVC, Spring Data JPA & Hibernate ORM 7
* **Connection Pool:** HikariCP (auto-configured default)
* **Security Utilities:** Spring Security Crypto (`BCryptPasswordEncoder`)
* **View Layer:** JSP & JSTL (`tomcat-embed-jasper`)
* **Database:** MariaDB 10.4+ / MySQL 8+ (`mariadb-java-client`)
* **Build Tool:** Apache Maven 3.9+
* **IDE & Server:** Spring Tool Suite (STS) / Eclipse, Embedded Tomcat / External Apache Tomcat 11+

## Project Architecture & Structure

The project follows the standard Spring Boot layout, eliminating boilerplate JavaConfig classes in favor of `TodoApplication` and `application.properties`:

```text
src/main
├── java/ro/ucv/inf/ead/todo
│   ├── TodoApplication.java         # @SpringBootApplication entry point & SpringBootServletInitializer
│   ├── controller                   # Spring MVC @Controller classes (UserController, TaskController, HomeController)
│   ├── dto                          # Data Transfer Objects with Jakarta Bean Validation annotations (UserDTO, TaskDTO)
│   ├── exception                    # Custom exceptions (RecordNotFoundException, DuplicateRecordException) & GlobalExceptionHandler
│   ├── model                        # JPA @Entity classes (User, Task)
│   ├── repository                   # Spring Data JPA repositories (UserRepository, TaskRepository)
│   └── service                      # Business logic and @Transactional boundaries (UserServiceImpl, TaskServiceImpl)
├── resources
│   ├── static                       # Static web assets (CSS, JS, images) served automatically at /**
│   └── application.properties       # Spring Boot server, MVC view resolver, HikariCP DataSource, and JPA settings
└── webapp
    └── WEB-INF
        └── jsp                      # JSP views (users.jsp, tasks.jsp, add/update forms, error.jsp, header/footer)
```

## Application Setup & Running Instructions

### 1. Database Configuration

Create a MariaDB / MySQL database named `db_todo` with UTF-8 (`utf8mb4`) support:

```sql
CREATE DATABASE db_todo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

By default, the application connects to MariaDB (e.g., XAMPP) using `root` with an empty password. You can adjust the connection parameters, server context path, and Hibernate properties in `src/main/resources/application.properties`:

```properties
# Server & Context Path configuration
server.port=8080
server.servlet.context-path=/todo

# Spring MVC JSP ViewResolver
spring.mvc.view.prefix=/WEB-INF/jsp/
spring.mvc.view.suffix=.jsp

# DataSource (with HikariCP)
# For MySQL server use: jdbc:mysql://localhost:3306/db_todo?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
spring.datasource.url=jdbc:mariadb://localhost:3306/db_todo?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=

# JPA / Hibernate configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.highlight_sql=true
```

*(Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`, so the `users` and `tasks` tables are created automatically on first startup.)*

### 2. Building the Project

Compile and package the web application using Maven:

```bash
mvn clean package
```

### 3. Running & Deploying the Application

#### Option A: Running Standalone with Embedded Tomcat (Development)

* **Using Maven Spring Boot plugin:**
  ```bash
  mvn spring-boot:run
  ```
* **From Spring Tool Suite (STS) / Eclipse:**
  1. Ensure the MariaDB / MySQL service is started.
  2. Right-click `TodoApplication.java` (or the project) $\rightarrow$ **Run As** $\rightarrow$ **Spring Boot App**.

Once started, open your browser and navigate to: [http://localhost:8080/todo/](http://localhost:8080/todo/)

#### Option B: Deploying on an External Apache Tomcat Server (`.war`)

When packaged with `<packaging>war</packaging>` and `SpringBootServletInitializer`, the application can also be deployed alongside other web applications on an external **Apache Tomcat 11+** server:

1. Copy `target/todo-boot.war` (or `todo.war`) into Tomcat's `webapps/` directory.
2. Start Tomcat (`bin/startup.sh` or `bin\startup.bat`).
3. *(Optional)* To customize database credentials or application settings per deployment without recompiling, edit `webapps/<app-name>/WEB-INF/classes/application.properties` directly after unpacking and reload the application from Tomcat Manager.

Once deployed, open your browser and navigate to: [http://localhost:8080/todo-boot/](http://localhost:8080/todo-boot/) (matching the `.war` archive name).