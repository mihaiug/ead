package ro.ucv.inf.ead.todo.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * Programmatic Servlet 3.0+ / Jakarta EE container initializer, replacing web.xml.
 * Automatically detected by the web container (e.g., Tomcat) at startup.
 */
public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

  /**
   * Registers the Root ApplicationContext (business services, security, and JPA beans).
   */
  @Override
  protected Class<?>[] getRootConfigClasses() {
    return new Class<?>[] { RootConfig.class };
  }

  /**
   * Registers the child WebApplicationContext for DispatcherServlet (controllers & view resolvers).
   */
  @Override
  protected Class<?>[] getServletConfigClasses() {
    return new Class<?>[] { WebMvcConfig.class };
  }

  /**
   * Maps DispatcherServlet to handle all incoming requests ("/").
   */
  @Override
  protected String[] getServletMappings() {
    return new String[] { "/" };
  }
}