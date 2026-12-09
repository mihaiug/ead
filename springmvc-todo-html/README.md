# ToDo List - Spring MVC Web Application (JavaConfig Version)

> **Modern Java-Based Configuration (`@Configuration` / JavaConfig):**
>
> This project uses **100% Java-based Spring configuration** (`WebAppInitializer`, `RootConfig`, `JpaConfig`, `WebMvcConfig`) along with externalized properties (`application.properties`), replacing legacy XML descriptors (`web.xml`, `applicationContext.xml`, `jpaContext.xml`, etc.). 
## Application Description

In this example, we implement a full-stack web application that manages a list of tasks assigned to users, demonstrating a classic layered Spring MVC architecture (**Controller → Service → Repository → Database**).

### Functional Requirements

1. **Users Management:** List all users, add a new user, edit user details (preserving the existing password if left blank), delete a user (protected against foreign key violations if tasks are assigned), and view tasks filtered by a specific user.
2. **Tasks Management:** List all tasks, filter tasks by assigned user, add a new task, edit an existing task (including status updates), and delete a task.

*(Note: This version uses `PasswordEncoder` (`BCryptPasswordEncoder`) for secure password storage, while full form-based authentication/authorization can be layered on top using Spring Security.)*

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

* **Java:** JDK 17+
* **Jakarta EE:** Jakarta EE 10 / 11 (Servlet 6.0, Jakarta Persistence 3.2, Jakarta Validation 3.1, Jakarta Tags / JSTL 3.0)
* **Spring Framework:** Spring 7 / Spring MVC 7
* **Data Access:** Spring Data JPA 4 & Hibernate ORM 7
* **Security Utilities:** Spring Security Crypto (`BCryptPasswordEncoder`)
* **View Layer:** JSP & JSTL (Jakarta Tags)
* **Database:** MySQL 8+
* **Build Tool:** Apache Maven 3.9+
* **IDE & Server:** Spring Tool Suite (STS) / Eclipse, Apache Tomcat 10.1+ / Eclipse Jetty 12+

## Project Architecture & Structure

The project follows the standard Maven web application layout without `web.xml`, organizing Java configuration classes, domain layers, externalized properties, and JSP views into clear packages:

```text
src/main
├── java/ro/ucv/inf/ead/todo
│   ├── config
│   │   ├── WebAppInitializer.java   # Programmatic Servlet 3.0+ initializer (replaces web.xml)
│   │   ├── RootConfig.java          # Root ApplicationContext: services, security, @Import(JpaConfig)
│   │   ├── JpaConfig.java           # DataSource, EntityManagerFactory (Hibernate 7), TransactionManager
│   │   └── WebMvcConfig.java        # DispatcherServlet context: @EnableWebMvc, ViewResolver, static resources
│   ├── controller                   # Spring MVC @Controller classes (UserController, TaskController, HomeController)
│   ├── dto                          # Data Transfer Objects with Jakarta Bean Validation annotations (UserDTO, TaskDTO)
│   ├── exception                    # Custom domain exceptions (RecordNotFoundException, DuplicateRecordException)
│   ├── model                        # JPA @Entity classes (User, Task)
│   ├── repository                   # Spring Data JPA repositories (UserRepository, TaskRepository)
│   └── service                      # Business logic and @Transactional boundaries (UserServiceImpl, TaskServiceImpl)
├── resources
│   └── application.properties       # Externalized JDBC connection and Hibernate settings
└── webapp
    └── WEB-INF
        └── jsp                      # JSP views (users.jsp, tasks.jsp, add/update forms, header/footer)
```

## Application Setup & Running Instructions

### 1. Database Configuration

Create a MySQL database named `db_todo` with UTF-8 (`utf8mb4`) support:

```sql
CREATE DATABASE db_todo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Optionally, create a dedicated database user. By default, the project connects using `root` with an empty password. You can adjust the connection parameters and Hibernate properties in `src/main/resources/application.properties`:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/db_todo?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
db.username=root
db.password=

hibernate.hbm2ddl.auto=update
hibernate.show_sql=false
hibernate.format_sql=true
hibernate.highlight_sql=true
```

*(Hibernate is configured with `hibernate.hbm2ddl.auto=update`, so the `users` and `tasks` tables are created automatically on first startup.)*

### 2. Building the Project

Compile and package the web application as a `.war` archive using Maven:

```bash
mvn clean package
```

### 3. Deploying and Running the Application

Because this application targets **Jakarta EE (`jakarta.servlet.*`, `jakarta.persistence.*`)**, it requires a Jakarta EE-compatible Servlet container such as **Apache Tomcat 10.1+** or **Eclipse Jetty 12+**.

#### Option A: Running with Maven Embedded Jetty

You can run the application directly from the command line without installing an external server using the Maven Jetty plugin:

```bash
mvn jetty:run
```

Once started, open your browser and navigate to: [http://localhost:8000/todo/](http://localhost:8000/todo/)

#### Option B: Deploying on Apache Tomcat 10.1+

* **From Spring Tool Suite (STS) / Eclipse:**
  1. Ensure the MySQL service is started.
  2. Configure an **Apache Tomcat v10.1** server runtime in the *Servers* view.
  3. Right-click the project $\rightarrow$ **Run As** $\rightarrow$ **Run on Server**.
* **Manual Deployment:**
  1. Copy `target/todo.war` into Tomcat's `webapps/` directory.
  2. Start Tomcat (`bin/startup.sh` or `bin\startup.bat`).

Once started, open your browser and navigate to: [http://localhost:8080/todo/](http://localhost:8080/todo/)