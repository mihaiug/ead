package ro.ucv.inf.ead.todo.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ro.ucv.inf.ead.todo.exception.RecordNotFoundException;
import ro.ucv.inf.ead.todo.model.Task;
import ro.ucv.inf.ead.todo.model.User;
import ro.ucv.inf.ead.todo.repository.TaskRepository;
import ro.ucv.inf.ead.todo.repository.UserRepository;

@Service("taskService")
@Transactional(readOnly = true)
public class TaskServiceImpl implements TaskService {

  private static final Logger logger = LoggerFactory.getLogger(TaskServiceImpl.class);

  private final TaskRepository taskRepository;
  private final UserRepository userRepository;

  public TaskServiceImpl(TaskRepository taskRepository, UserRepository userRepository) {
    this.taskRepository = taskRepository;
    this.userRepository = userRepository;
  }

  @Override
  public Task findTask(Long taskId) {
    return taskRepository.findById(taskId).orElse(null);
  }

  @Override
  public List<Task> findAllTasks() {
    return taskRepository.findAll();
  }

  @Override
  public List<Task> findUserTasks(Long userId) {
    return taskRepository.findByUser_Id(userId);
  }

  @Override
  @Transactional
  public Task add(Task task) {
    // Ensure the assigned user exists in the database before saving the task.
    User user = resolveUser(task);
    task.setUser(user);
    return taskRepository.save(task);
  }

  @Override
  @Transactional
  public Task update(Task task) {
    Task existingTask = taskRepository.findById(task.getId()).orElse(null);
    if (existingTask == null) {
      String errorMessage = "Task with id " + task.getId() + " not found";
      logger.error(errorMessage);
      throw new RecordNotFoundException(errorMessage);
    }

    // Validate and load the managed User entity before updating the association.
    User user = resolveUser(task);

    // Copy all matching properties from the detached task object into the managed entity,
    // automatically supporting any new fields added to Task in the future.
    // We ignore "id" and "user" because the user association is resolved explicitly above.
    BeanUtils.copyProperties(task, existingTask, "id", "user");
    existingTask.setUser(user);

    return taskRepository.save(existingTask);
  }

  @Override
  @Transactional
  public void delete(Long taskId) {
    Task task = taskRepository.findById(taskId).orElse(null);
    logger.debug("Delete task with id: {}", taskId);
    if (task != null) {
      taskRepository.deleteById(taskId);
    } else {
      String errorMessage = "Task with id " + taskId + " not found";
      logger.error(errorMessage);
      throw new RecordNotFoundException(errorMessage);
    }
  }

  private User resolveUser(Task task) {
    if (task.getUser() == null || task.getUser().getId() == null) {
      String errorMessage = "Task must be assigned to a valid user";
      logger.error(errorMessage);
      throw new RecordNotFoundException(errorMessage);
    }
    Long userId = task.getUser().getId();
    return userRepository.findById(userId).orElseThrow(() -> {
      String errorMessage = "User with id " + userId + " not found";
      logger.error(errorMessage);
      return new RecordNotFoundException(errorMessage);
    });
  }

}