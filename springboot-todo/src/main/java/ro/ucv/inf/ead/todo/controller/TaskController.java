package ro.ucv.inf.ead.todo.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import ro.ucv.inf.ead.todo.dto.TaskDTO;
import ro.ucv.inf.ead.todo.exception.RecordNotFoundException;
import ro.ucv.inf.ead.todo.model.Task;
import ro.ucv.inf.ead.todo.model.User;
import ro.ucv.inf.ead.todo.service.TaskService;
import ro.ucv.inf.ead.todo.service.UserService;

@Controller
public class TaskController {

  private static final Logger logger = LoggerFactory.getLogger(TaskController.class);

  private final TaskService taskService;
  private final UserService userService;

  @Autowired
  public TaskController(TaskService taskService, UserService userService) {
    this.taskService = taskService;
    this.userService = userService;
  }

  @GetMapping("/tasks")
  public String getTasks(Model model) {
    List<Task> tasks = taskService.findAllTasks();
    model.addAttribute("tasks", tasks);
    return "tasks";
  }

  @GetMapping("/task/add")
  public String getAddTaskForm(Model model) {
    populateUsers(model); // Add list of users to model to populate the users selector.
    model.addAttribute("task", new TaskDTO());
    return "add-task";
  }

  /**
   * This method will be called on form submission, handling POST request for
   * saving task in database. It also validates the task input.
   */
  @PostMapping("/task/add")
  public String addTaskForm(@Valid @ModelAttribute("task") TaskDTO taskDTO, BindingResult result,
      Model model, RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      logger.error("Add task validation error: {}", result.getAllErrors());
      populateUsers(model); // Add list of users to model to populate the users selector.
      return "add-task";
    }

    try {
      Task task = new Task();
      // Copy matching fields from DTO to entity (automatically supports new fields added later).
      BeanUtils.copyProperties(taskDTO, task, "id", "status");
      task.setStatus(Task.Status.NOT_STARTED);
      task.setUser(new User(taskDTO.getUserId()));

      taskService.add(task);
      redirectAttributes.addFlashAttribute("message", "Task successfully added.");
      return "redirect:/tasks";
    } catch (RecordNotFoundException e) {
      logger.error("Add task error: {}", e.getMessage());
      redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
      return "redirect:/tasks";
    }
  }

  @GetMapping("/task/update")
  public String getEditTaskForm(@RequestParam("id") Long id, Model model, RedirectAttributes redirectAttributes) {
    Task task = taskService.findTask(id);
    if (task == null) {
      logger.error("Edit error: Task with id {} not found", id);
      redirectAttributes.addFlashAttribute("errorMessage", "Task with specified id not found.");
      return "redirect:/tasks";
    }

    logger.debug("Edit task {}", task);
    // Create and put a TaskDTO needed to edit task.
    TaskDTO taskDTO = new TaskDTO();
    BeanUtils.copyProperties(task, taskDTO);
    if (task.getUser() != null) {
      taskDTO.setUserId(task.getUser().getId());
    }

    model.addAttribute("task", taskDTO);
    // Add to model supplementary attributes needed to construct the edit form.
    populateEditFormAttributes(model);
    return "update-task";
  }

  @PostMapping("/task/update")
  public String updateTask(@Valid @ModelAttribute("task") TaskDTO taskDTO, BindingResult result,
      Model model, RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      logger.error("Update task validation error: {}", result.getAllErrors());
      populateEditFormAttributes(model);
      return "update-task";
    }

    try {
      Task task = new Task();
      // Copy matching fields from DTO to entity (automatically supports new fields added later).
      BeanUtils.copyProperties(taskDTO, task);
      task.setUser(new User(taskDTO.getUserId()));

      taskService.update(task);
      redirectAttributes.addFlashAttribute("message", "Task successfully updated.");
      return "redirect:/tasks";
    } catch (RecordNotFoundException e) {
      logger.error("Update task error: {}", e.getMessage());
      redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
      return "redirect:/tasks";
    }
  }

  @GetMapping("/task/delete")
  public String deleteTask(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
    try {
      taskService.delete(id);
      redirectAttributes.addFlashAttribute("message", "Task successfully deleted.");
    } catch (Exception e) {
      logger.error("Delete error for task id {}: {}", id, e.getMessage());
      redirectAttributes.addFlashAttribute("errorMessage", "Delete error: " + e.getMessage());
    }
    return "redirect:/tasks";
  }

  private void populateUsers(Model model) {
    List<User> users = userService.findAllUsers();
    model.addAttribute("users", users);
  }

  private void populateEditFormAttributes(Model model) {
    populateUsers(model);
    model.addAttribute("statuses", Task.Status.values());
  }
}