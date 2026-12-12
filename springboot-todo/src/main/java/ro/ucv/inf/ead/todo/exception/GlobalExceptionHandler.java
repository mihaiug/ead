package ro.ucv.inf.ead.todo.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Global exception handler for Spring MVC controllers.
 *
 * <p>Uses {@link ControllerAdvice} to intercept uncaught exceptions thrown by any controller
 * or service layer and render a user-friendly {@code error.jsp} page with the appropriate
 * HTTP status code (avoiding Spring Boot's default Whitelabel Error Page).
 */
@ControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  public static final String DEFAULT_ERROR_VIEW = "error";

  /**
   * Handles missing entities (404) and renders the custom JSP error page.
   */
  @ExceptionHandler(RecordNotFoundException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public String handleRecordNotFound(RecordNotFoundException ex,
                                     HttpServletRequest req,
                                     Model model) {
    logger.warn("Record not found at [{}]: {}", req.getRequestURI(), ex.getMessage());

    model.addAttribute("statusCode", HttpStatus.NOT_FOUND.value());
    model.addAttribute("errorMessage", ex.getMessage());
    model.addAttribute("url", req.getRequestURL());

    return DEFAULT_ERROR_VIEW;
  }
  
  /**
   * Handles duplicate resource attempts (409 Conflict) if not caught locally in a form controller.
   */
  @ExceptionHandler(DuplicateRecordException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public String handleDuplicateRecord(DuplicateRecordException ex,
                                      HttpServletRequest req,
                                      Model model) {
    logger.warn("Duplicate record at [{}]: {}", req.getRequestURI(), ex.getMessage());

    model.addAttribute("statusCode", HttpStatus.CONFLICT.value());
    model.addAttribute("errorMessage", ex.getMessage());
    model.addAttribute("url", req.getRequestURL());

    return DEFAULT_ERROR_VIEW;
  }

  /**
   * Fallback handler for all other unhandled exceptions (500).
   */
  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public String defaultErrorHandler(HttpServletRequest req,
                                    Exception ex,
                                    Model model) {
    logger.error("Unexpected error while processing [{}]", req.getRequestURI(), ex);

    model.addAttribute("statusCode", HttpStatus.INTERNAL_SERVER_ERROR.value());
    model.addAttribute("errorMessage", "An unexpected error occurred. Please try again later.");
    model.addAttribute("url", req.getRequestURL());

    return DEFAULT_ERROR_VIEW;
  }
}