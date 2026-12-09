package ro.ucv.inf.ead.todo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;

/**
 * Spring Web MVC configuration for the DispatcherServlet child context.
 */
@Configuration
@EnableWebMvc // Activates Spring MVC annotations (@Controller, @RequestMapping, validation, etc.)
@ComponentScan(basePackages = "ro.ucv.inf.ead.todo.controller") // Scans only web controllers
public class WebMvcConfig implements WebMvcConfigurer {

  /**
   * Resolves logical view names (e.g., "todos") to physical JSP paths (/WEB-INF/jsp/todos.jsp).
   */
  @Bean
  public ViewResolver viewResolver() {
    InternalResourceViewResolver resolver = new InternalResourceViewResolver();
    resolver.setViewClass(JstlView.class);
    resolver.setPrefix("/WEB-INF/jsp/");
    resolver.setSuffix(".jsp");
    return resolver;
  }

  /**
   * Maps public /resources/** URLs directly to static assets (CSS, JS, images).
   */
  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    registry.addResourceHandler("/resources/**")
            .addResourceLocations("/resources/");
  }
}