# ToDo List - Spring MVC Web Application (Bootstrap Interface Version)

> **Important Configuration Notice (Legacy / Deprecated Style):**
>
> This version uses **XML-based Spring configuration** (`web.xml`, `todo-dispatcher-servlet.xml`, `applicationContext.xml`, `jpaContext.xml`). In modern Spring Framework (Spring 6 / Spring 7+) and Jakarta EE 10+ applications, **XML configuration is considered legacy/deprecated** in favor of **Java-based configuration (`@Configuration` / Java Config)** and `WebApplicationInitializer`, which provide compile-time type safety, easier refactoring, and cleaner integration with Spring Boot.
>
> This XML version is maintained strictly for educational and historical comparison purposes. For new projects, **Java Config is strongly recommended**.

 👉 See the modern equivalent in the companion project: **[`springmvc-todo-html`](../springmvc-todo-html)**.

## Application Description

In this example, we implement a full-stack web application that manages a list of tasks assigned to users, demonstrating a classic layered Spring MVC architecture (**Controller → Service → Repository → Database**).

### Functional Requirements

1. **Users Management:** List all users, add a new user, edit user details (preserving the existing password if left blank), delete a user (protected against foreign key violations if tasks are assigned), and view tasks filtered by a specific user.
2. **Tasks Management:** List all tasks, filter tasks by assigned user, add a new task, edit an existing task (including status updates), and delete a task.

*(Note: This version uses `PasswordEncoder` for secure password storage, while full form-based authentication/authorization can be layered on top using Spring Security.)*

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

The project follows the standard Maven web application layout, separating Java source code, XML configuration files, and JSP view templates into clear directories:

```text
src/main
├── java/ro/ucv/inf/ead/todo
│   ├── controller   # Spring MVC @Controller classes (UserController, TaskController, HomeController)
│   ├── dto          # Data Transfer Objects with Jakarta Bean Validation annotations (UserDTO, TaskDTO)
│   ├── exception    # Custom domain exceptions (RecordNotFoundException, DuplicateRecordException)
│   ├── model        # JPA @Entity classes (User, Task)
│   ├── repository   # Spring Data JPA repositories (UserRepository, TaskRepository)
│   └── service      # Business logic and @Transactional boundaries (UserServiceImpl, TaskServiceImpl)
├── resources
│   ├── applicationContext.xml       # Root application context (shared beans such as PasswordEncoder)
│   ├── jpaContext.xml               # DataSource, EntityManagerFactory (Hibernate 7), TransactionManager, JPA Repositories
│   └── todo-dispatcher-servlet.xml  # Spring MVC component scan, ViewResolver, validation, and static resources
└── webapp
    └── WEB-INF
        ├── jsp                      # JSP views (users.jsp, tasks.jsp, add/update forms, header/footer)
        └── web.xml                  # Front Controller (DispatcherServlet) & CharacterEncodingFilter declarations
```

## Application Setup & Running Instructions

### 1. Database Configuration

Create a MySQL database named `db_todo` with UTF-8 (`utf8mb4`) support:

```sql
CREATE DATABASE db_todo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Optionally, create a dedicated database user. By default, the project connects using `root` with an empty password. You can update the connection parameters in `src/main/resources/jpaContext.xml`:

```xml
<!-- The database connection details -->
<bean id="dataSource" class="org.springframework.jdbc.datasource.DriverManagerDataSource">
    <property name="driverClassName" value="com.mysql.cj.jdbc.Driver" />
    <property name="url" value="jdbc:mysql://localhost:3306/db_todo?useSSL=false&amp;allowPublicKeyRetrieval=true&amp;serverTimezone=UTC" />
    <property name="username" value="root" />
    <property name="password" value="" />
</bean>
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

Once started, open your browser and navigate to: [http://localhost:8000/todo-xmlconfig/](http://localhost:8000/todo-xmlconfig/)

#### Option B: Deploying on Apache Tomcat 10.1+

* **From Spring Tool Suite (STS) / Eclipse:**
  1. Configure an **Apache Tomcat v10.1** server runtime in the *Servers* view.
  2. Right-click the project $\rightarrow$ **Run As** $\rightarrow$ **Run on Server**.
* **Manual Deployment:**
  1. Copy `target/todo-xmlconfig.war` into Tomcat's `webapps/` directory.
  2. Start Tomcat (`bin/startup.sh` or `bin\startup.bat`).

Once started, open your browser and navigate to: [http://localhost:8080/todo-xmlconfig/](http://localhost:8080/todo-xmlconfig/)