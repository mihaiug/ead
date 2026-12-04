# Spring MVC - Hello World (Java Configuration)

This example demonstrates a simple **"Hello World"** web application built with [Spring MVC 7](https://docs.spring.io/spring-framework/reference/web/webmvc.html) and **Jakarta EE 10** (Servlet 6.0, JSP 3.1, JSTL 3.0) using **modern Java-based configuration** (`@Configuration` and `@EnableWebMvc`).

## Configuration Overview

The application is configured purely in Java inside the `ro.ucv.inf.ead.helloworld.config` package, leveraging Servlet 3.0+ / Jakarta Servlet 6.0 programmatic registration:

### 1. `WebAppInitializer.java`
Extends `AbstractAnnotationConfigDispatcherServletInitializer` to programmatically register the Spring `DispatcherServlet` (front controller) and initialize both the root and web application contexts without needing a deployment descriptor.

```java
package ro.ucv.inf.ead.helloworld.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[] { RootConfig.class };
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[] { WebConfig.class };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }
}
```

### 2. `RootConfig.java`
Annotated with `@Configuration` and `@ComponentScan`, configuring the root `WebApplicationContext` (service and business layer beans).

```java
package ro.ucv.inf.ead.helloworld.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.stereotype.Controller;

@Configuration
@ComponentScan(
    basePackages = "ro.ucv.inf.ead.helloworld",
    excludeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, value = Controller.class)
)
public class RootConfig {
}
```

### 3. `WebConfig.java`
Annotated with `@Configuration` and `@EnableWebMvc` (implementing `WebMvcConfigurer`), configuring the web `WebApplicationContext` (`@Controller` scanning, static resource handling, and the `InternalResourceViewResolver` for JSP views).

```java
package ro.ucv.inf.ead.helloworld.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "ro.ucv.inf.ead.helloworld.web")
public class WebConfig implements WebMvcConfigurer {

    @Bean
    public ViewResolver viewResolver() {
        InternalResourceViewResolver resolver = new InternalResourceViewResolver();
        resolver.setViewClass(JstlView.class);
        resolver.setPrefix("/WEB-INF/jsp/");
        resolver.setSuffix(".jsp");
        return resolver;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/resources/**")
                .addResourceLocations("/resources/");
    }
}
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
cd /d d:\workspace\springmvc-helloworld-javaconfig
mvn clean package
```

This command generates `target/springmvc-helloworld-javaconfig.war`, which can be deployed to any Jakarta EE 10+ compatible servlet container (such as Apache Tomcat 10.1+ or Eclipse Jetty 12).

To deploy it manually to Tomcat, copy `target/springmvc-helloworld-javaconfig.war` into `tomcat-install-directory\webapps` and start the server:

```bat
cd /d tomcat-install-directory\bin
startup.bat
```

Once started, access the application at: [http://localhost:8080/springmvc-helloworld-javaconfig/](http://localhost:8080/springmvc-helloworld-javaconfig/)

#### Run directly with Embedded Jetty 12
Alternatively, you can start the application directly without installing an external server using the configured **Eclipse Jetty 12 (`ee10`)** Maven plugin:

```bat
cd /d d:\workspace\springmvc-helloworld-javaconfig
mvn jetty:run
```

This starts the embedded Jetty server on port `8000` (with automatic hot-redeploy every 2 seconds). Open your browser and navigate to:

* [http://localhost:8000/springmvc-helloworld-javaconfig/](http://localhost:8000/springmvc-helloworld-javaconfig/)

---

### 2. Using Spring Tool Suite (STS)

To import and run the project inside STS on **Apache Tomcat 10.1+**:

1. **Import the project:**
   * Go to `File -> Import -> Maven -> Existing Maven Projects`
   * Select the root folder of the `springmvc-helloworld-javaconfig` project (e.g., `d:\workspace\springmvc-helloworld-javaconfig`) and click **Finish**.
2. **Run on Tomcat Server:**
   * In the `Package Explorer` view, right-click on the `springmvc-helloworld-javaconfig` project.
   * Select `Run As -> Run on Server`, choose your configured **Tomcat v10.1 Server**, and click **Finish**.
   * Access the application at [http://localhost:8080/springmvc-helloworld-javaconfig/](http://localhost:8080/springmvc-helloworld-javaconfig/).