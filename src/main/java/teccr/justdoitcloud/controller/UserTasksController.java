package teccr.justdoitcloud.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import teccr.justdoitcloud.data.Task;
import teccr.justdoitcloud.data.User;
import teccr.justdoitcloud.service.TaskService;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Controller
@RequestMapping("/user/tasks")
@SessionAttributes("user")
public class UserTasksController {

    private final TaskService taskService;

    public UserTasksController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public String showUserTasks(Model model) {
        model.addAttribute("newTask", new Task( null, "", LocalDateTime.now(), null, Task.Status.INPROGRESS));
        // Retrieve user tasks and add to user object in session
        User user = (User) model.getAttribute("user");
        if (user != null) {
            user.setTasks(taskService.getTasksForUser(user));
        }

        return "usertasks";
    }

    @PostMapping
    public String addTask(@Valid @ModelAttribute(name = "newTask") Task newTask,
                          Errors errors,
                          @ModelAttribute("user") User user) {
        log.info("Adding task: " + newTask);
        if (errors.hasErrors()) {
            return "usertasks";
        }

        taskService.addTaskToUser(user, newTask);
        return "redirect:/user/tasks";
    }

    // GraphQL query mapping for tasksForUser(userId: ID!): [Task!]!
    @QueryMapping
    public List<Task> tasksForUser(@Argument("userId") Long userId) {
        return taskService.getTasksForUserId(userId);
    }

    @MutationMapping
    public Task addTaskForUser(@Argument("userId") Long userId,
                               @Argument("description") String description,
                               @Argument("status") Task.Status status) {
        return taskService.addTaskForUser(userId, description, status);
    }

    @MutationMapping
    public Task updateTask(@Argument("id") Long id,
                           @Argument("description") String description,
                           @Argument("status") Task.Status status) {
        return taskService.updateTask(id, description, status);
    }

    @MutationMapping
    public Boolean deleteTask(@Argument("id") Long id) {
        return taskService.deleteTask(id);
    }
}
