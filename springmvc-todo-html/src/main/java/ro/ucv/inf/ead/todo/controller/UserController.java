package ro.ucv.inf.ead.todo.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ValidationUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import ro.ucv.inf.ead.todo.dto.UserDTO;
import ro.ucv.inf.ead.todo.exception.DuplicateRecordException;
import ro.ucv.inf.ead.todo.exception.RecordNotFoundException;
import ro.ucv.inf.ead.todo.model.Task;
import ro.ucv.inf.ead.todo.model.User;
import ro.ucv.inf.ead.todo.service.TaskService;
import ro.ucv.inf.ead.todo.service.UserService;

@Controller
public class UserController {

  private static final Logger logger = LoggerFactory.getLogger(UserController.class);

  private final UserService userService;
  private final TaskService taskService;
  private final PasswordEncoder passwordEncoder;

  @Autowired
  public UserController(UserService userService, TaskService taskService, PasswordEncoder passwordEncoder) {
    this.userService = userService;
    this.taskService = taskService;
    this.passwordEncoder = passwordEncoder;
  }

  @GetMapping("/users")
  public String getUsers(Model model) {
    List<User> users = userService.findAllUsers();
    model.addAttribute("users", users);
    return "users";
  }

  @GetMapping("/user/{userId}/tasks")
  public String getUserTasks(@PathVariable("userId") Long userId, Model model, RedirectAttributes redirectAttributes) {
    User user = userService.findUser(userId);
    if (user == null) {
      redirectAttributes.addFlashAttribute("errorMessage", "User not found.");
      return "redirect:/users";
    }

    List<Task> tasks = taskService.findUserTasks(userId);
    model.addAttribute("tasks", tasks);
    model.addAttribute("filteredUser", user);
    return "tasks";
  }
  
  @GetMapping("/user/add")
  public String getAddUserForm(Model model) {
    model.addAttribute("user", new UserDTO());
    return "add-user";
  }

  /**
   * This method will be called on form submission, handling POST request for
   * adding user in database. It also validates the user input.
   */
  @PostMapping("/user/add")
  public String addUserForm(@Valid @ModelAttribute("user") UserDTO user, BindingResult result,
      RedirectAttributes redirectAttributes) {
    ValidationUtils.rejectIfEmptyOrWhitespace(result, "password", "notEmpty.password", "Password can not be empty");
    if (result.hasErrors()) {
      logger.error("Add user error: {}", result.getAllErrors());
      return "add-user";
    }

    try {
      User userToAdd = new User();
      // Copy matching fields from DTO to entity (ignoring id and password, which is encoded explicitly).
      BeanUtils.copyProperties(user, userToAdd, "id", "password");
      // Before save encode password.
      userToAdd.setPassword(passwordEncoder.encode(user.getPassword()));
      userService.add(userToAdd);
    } catch (DuplicateRecordException e) {
      result.rejectValue("email", "duplicate", "Email already used");
      logger.error("Add user error: {}", result.getAllErrors());
      return "add-user";
    }

    redirectAttributes.addFlashAttribute("message", "Successfully added.");
    return "redirect:/users";
  }

  @GetMapping("/user/update")
  public String getEditUserForm(Model model, @RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
    User existingUser = userService.findUser(id);
    if (existingUser != null) {
      UserDTO user = new UserDTO();
      BeanUtils.copyProperties(existingUser, user, "password");
      user.setPassword(null); // Do not send encoded password to the form.
      model.addAttribute("user", user);
      return "update-user";
    } else {
      redirectAttributes.addFlashAttribute("errorMessage", "User not found.");
      return "redirect:/users";
    }
  }

  @PostMapping("/user/update")
  public String updateUser(@Valid @ModelAttribute("user") UserDTO user, BindingResult result,
      RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      logger.error("Update user error: {}", result.getAllErrors());
      return "update-user";
    }

    try {
      User userToUpdate = new User();
      // Copy matching fields from DTO to entity; password is ignored and set only if a new one was entered.
      // UserServiceImpl.update() will keep the existing password when userToUpdate.getPassword() is null.
      BeanUtils.copyProperties(user, userToUpdate, "password");
      if (user.getPassword() != null && !user.getPassword().isBlank()) {
        userToUpdate.setPassword(passwordEncoder.encode(user.getPassword()));
      }

      userService.update(userToUpdate);
    } catch (DuplicateRecordException e) {
      result.rejectValue("email", "duplicate", "New email address already used by another user");
      logger.error("Update user error: {}", result.getAllErrors());
      return "update-user";
    } catch (RecordNotFoundException e) {
      redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
      return "redirect:/users";
    }

    redirectAttributes.addFlashAttribute("message", "Successfully updated.");
    return "redirect:/users";
  }

  @GetMapping("/user/delete")
  public String deleteUser(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
    try {
      userService.delete(id);
      redirectAttributes.addFlashAttribute("message", "Successfully deleted.");
    } catch (DataIntegrityViolationException e) {
      String errorMessage = "Can not delete user because tasks are assigned";
      logger.error(errorMessage);
      redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
    } catch (Exception e) {
      logger.error("Delete user error for id {}: {}", id, e.getMessage());
      redirectAttributes.addFlashAttribute("errorMessage", "Delete error: " + e.getMessage());
    }

    return "redirect:/users";
  }
}