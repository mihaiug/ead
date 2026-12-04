# Spring MVC - Hello World (XML Configuration)

This example demonstrates a simple **"Hello World"** web application built with [Spring MVC 7](https://docs.spring.io/spring-framework/reference/web/webmvc.html) and **Jakarta EE 10** (Servlet 6.0, JSP 3.1, JSTL 3.0) using **classic XML-based configuration**.

> **Note on XML Configuration (Deprecated):**  
> This project uses traditional XML configuration (`web.xml`, `applicationContext.xml`, and `hello-dispatcher-servlet.xml`) for educational purposes, to illustrate how Spring MVC wires the `DispatcherServlet` and application contexts internally.  
> In **Spring Framework 7**, the XML configuration namespace for Spring MVC (`<mvc:... />`) is **deprecated**. For modern applications, it is recommended to use **Java-based configuration (`@Configuration` and `@EnableWebMvc`)**.  
> 👉 See the modern equivalent in the companion project: **[`springmvc-helloworld-javaconfig`](../springmvc-helloworld-javaconfig)**.

## Configuration Overview

The application is configured using three XML descriptors inside `src/main/webapp/WEB-INF/`:

### 1. `web.xml`
The Jakarta Servlet 6.0 deployment descriptor that registers Spring's `DispatcherServlet` (front controller) and `ContextLoaderListener` (root application context loader).

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee
                             https://jakarta.ee/xml/ns/jakartaee/web-app_6_0.xsd"
         version="6.0">

  <display-name>Spring MVC Hello World Web Application</display-name>

  <!-- Spring DispatcherServlet handling incoming HTTP requests -->
  <servlet>
    <servlet-name>hello-dispatcher</servlet-name>
    <servlet-class>org.springframework.web.servlet.DispatcherServlet</servlet-class>
    <init-param>
      <param-name>contextConfigLocation</param-name>
      <param-value>/WEB-INF/hello-dispatcher-servlet.xml</param-value>
    </init-param>
    <load-on-startup>1</load-on-startup>
  </servlet>

  <servlet-mapping>
    <servlet-name>hello-dispatcher</servlet-name>
    <url-pattern>/</url-pattern>
  </servlet-mapping>

  <!-- Spring Root WebApplicationContext loader -->
  <listener>
    <listener-class>org.springframework.web.context.ContextLoaderListener</listener-class>
  </listener>

  <context-param>
    <param-name>contextConfigLocation</param-name>
    <param-value>/WEB-INF/applicationContext.xml</param-value>
  </context-param>

</web-app>
```

### 2. `applicationContext.xml`
Defines the root `WebApplicationContext`, scanning non-web components (`@Service`, `@Repository`, etc.) while excluding `@Controller` beans.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context"
       xsi:schemaLocation="http://www.springframework.org/schema/beans
                           https://www.springframework.org/schema/beans/spring-beans.xsd
                           https://www.springframework.org/schema/context
                           https://www.springframework.org/schema/context/spring-context.xsd">

  <context:component-scan base-package="ro.ucv.inf.ead.helloworld">
    <context:exclude-filter type="annotation" expression="org.springframework.stereotype.Controller" />
  </context:component-scan>

</beans>
```

### 3. `hello-dispatcher-servlet.xml`
Defines the web `WebApplicationContext` associated with `DispatcherServlet`, enabling Spring MVC annotations, scanning controllers, serving static resources, and configuring the `InternalResourceViewResolver` for JSP views.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context"
       xmlns:mvc="http://www.springframework.org/schema/mvc"
       xsi:schemaLocation="http://www.springframework.org/schema/beans
                           https://www.springframework.org/schema/beans/spring-beans.xsd
                           https://www.springframework.org/schema/context
                           https://www.springframework.org/schema/context/spring-context.xsd
                           https://www.springframework.org/schema/mvc
                           https://www.springframework.org/schema/mvc/spring-mvc.xsd">

  <!-- Enable @Controller programming model -->
  <mvc:annotation-driven />

  <!-- Scan web controllers -->
  <context:component-scan base-package="ro.ucv.inf.ead.helloworld.web" />

  <!-- Serve static resources -->
  <mvc:resources mapping="/resources/**" location="/resources/" />

  <!-- Resolve logical view names to /WEB-INF/jsp/*.jsp -->
  <bean class="org.springframework.web.servlet.view.InternalResourceViewResolver">
    <property name="viewClass" value="org.springframework.web.servlet.view.JstlView" />
    <property name="prefix" value="/WEB-INF/jsp/" />
    <property name="suffix" value=".jsp" />
  </bean>

</beans>
```

## Requirements

In order to compile and run this application, the following software is required:

* **JDK 17+** (Java 17 or newer)
* [Apache Maven](https://maven.apache.org/) 3.9+
* [Apache Tomcat](https://tomcat.apache.org/) **10.1+** (or Tomcat 11)
* [Spring Tool Suite (STS)](https://spring.io/tools) or any Java IDE with Maven support

## Compile and Run the Application

After downloading or cloning the project, you can build and run it either from the command line using Maven or directly inside Spring Tool Suite.

### 1. Using Maven

#### Build the WAR archive
To compile the project and package it as a `.war` file, run:

```bat
cd /d d:\workspace\springmvc-helloworld-xml
mvn clean package
```

This command generates `target/springmvc-helloworld-xml.war`, which can be deployed to any Jakarta EE 10+ compatible servlet container (such as Apache Tomcat 10.1+ or Eclipse Jetty 12).

To deploy it manually to Tomcat, copy `target/springmvc-helloworld-xml.war` into `tomcat-install-directory\webapps` and start the server:

```bat
cd /d tomcat-install-directory\bin
startup.bat
```

Once started, access the application at: [http://localhost:8080/springmvc-helloworld-xml/](http://localhost:8080/springmvc-helloworld-xml/)

#### Run directly with Embedded Jetty 12
Alternatively, you can start the application directly without installing an external server using the configured **Eclipse Jetty 12 (`ee10`)** Maven plugin:

```bat
cd /d d:\workspace\springmvc-helloworld-xml
mvn jetty:run
```

This starts the embedded Jetty server on port `8000` (with automatic hot-redeploy every 2 seconds). Open your browser and navigate to:

* [http://localhost:8000/springmvc-helloworld-xml/](http://localhost:8000/springmvc-helloworld-xml/)

---

### 2. Using Spring Tool Suite (STS)

To import and run the project inside STS on **Apache Tomcat 10.1+**:

1. **Import the project:**
   * Go to `File -> Import -> Maven -> Existing Maven Projects`
   * Select the root folder of the `springmvc-helloworld-xml` project (e.g., `d:\workspace\springmvc-helloworld-xml`) and click **Finish**.
2. **Run on Tomcat Server:**
   * In the `Package Explorer` view, right-click on the `springmvc-helloworld-xml` project.
   * Select `Run As -> Run on Server`, choose your configured **Tomcat v10.1 Server**, and click **Finish**.
   * Access the application at [http://localhost:8080/springmvc-helloworld-xml/](http://localhost:8080/springmvc-helloworld-xml/).