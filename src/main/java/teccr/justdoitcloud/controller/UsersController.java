package teccr.justdoitcloud.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import teccr.justdoitcloud.data.Task;
import teccr.justdoitcloud.data.User;
import teccr.justdoitcloud.service.TaskService;
import teccr.justdoitcloud.service.UserService;

import java.util.List;
import java.util.Optional;

@Slf4j
@Controller
public class UsersController {

    private final UserService userService;
    private final TaskService taskService;

    public UsersController(UserService userService, TaskService taskService) {
        this.userService = userService;
        this.taskService = taskService;
    }

    @QueryMapping
    public User getUser(@Argument Long id) {
        Optional<User> userOpt = userService.findById(id);
        if (userOpt.isEmpty()) {
            return null;
        }
        return userOpt.get();
    }

    @SchemaMapping
    public List<Task> tasks(User user) {
        return taskService.getTasksForUser(user);
    }
}
