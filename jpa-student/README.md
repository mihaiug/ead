JPA Student Demo Application
===================================

This tutorial shows how can be used __Java Persistence API (JPA)__ to implement basic CRUD operations on a database.


Database configuration
----------------------
In order to run this application you must create a MySQL database called `jpastudent`:

```sql
CREATE DATABASE db_jpa_student CHARACTER SET utf8 COLLATE utf8_general_ci;
```
Optionally, you can add a database user to connect to database. In our case we use default `root` without password. 

The database connection details can be changed from file `src/main/resources/META-INF/persistence.xml`:

```xml 
<?xml version="1.0" encoding="UTF-8"?>
<persistence version="3.0"
  xmlns="https://jakarta.ee/xml/ns/persistence"
  xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence
                      https://jakarta.ee/xml/ns/persistence/persistence_3_0.xsd">

  <persistence-unit name="student-punit" transaction-type="RESOURCE_LOCAL">
    <provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>
    <properties>
      <!-- Configuring JDBC properties -->
      <property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/db_jpa_student" />
      <property name="jakarta.persistence.jdbc.user" value="root" />
      <property name="jakarta.persistence.jdbc.password" value="" />
      <property name="jakarta.persistence.jdbc.driver" value="com.mysql.cj.jdbc.Driver" />

      <!-- Hibernate properties -->
      <!-- In Hibernate 6, the dialect is automatically detected from the JDBC connection -->
      <!-- <property name="hibernate.dialect" value="org.hibernate.dialect.MySQLDialect" /> -->
      <!-- <property name="hibernate.dialect" value="org.hibernate.dialect.MariaDBDialect" /> -->
      <property name="hibernate.hbm2ddl.auto" value="update" /> <!-- Use value="update" if you want to keep existing data -->
      <property name="hibernate.format_sql" value="true" />
      <property name="hibernate.show_sql" value="false" /> <!-- Use value="true" if you want to display SQL queries -->
      <property name="hibernate.connection.handling_mode" value="DELAYED_ACQUISITION_AND_HOLD" />
    </properties>
  </persistence-unit>

</persistence>
```

Database Schema
---------------
The following image shows the database schema used in this application: 

![Database Schema](db-schema.png "Student Database Schema")

A _student_ has an address and one or more _phones_. Each _student_ is enrolled to a set of _courses_.
