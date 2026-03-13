package teccr.justdoitcloud.service;

import org.springframework.stereotype.Service;
import teccr.justdoitcloud.data.Task;
import teccr.justdoitcloud.data.User;
import teccr.justdoitcloud.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getTasksForUser(User user) {
        return taskRepository.findByUserId(user.getId());
    }

    public void addTaskToUser(User user, Task task) {
        task.setUserId(user.getId());
        taskRepository.save(task);
    }

    public List<Task> getTasksForUserId(Long userId) {
        return taskRepository.findByUserId(userId);
    }

    public Task addTaskForUser(Long userId, String description, Task.Status status) {
        if (status == null) {
            status = Task.Status.PENDING;
        }
        Task t = new Task(null, description, LocalDateTime.now(), null, status);
        t.setUserId(userId);
        return taskRepository.save(t);
    }

    public Task updateTask(Long id, String description, Task.Status status) {
        Optional<Task> opt = taskRepository.findById(id);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Task not found: " + id);
        }
        Task existing = opt.get();
        String newDescription = description != null ? description : existing.getDescription();
        Task.Status newStatus = status != null ? status : existing.getStatus();

        Task updated = new Task(existing.getId(), newDescription, existing.getCreatedAt(), null, newStatus);
        updated.setUserId(existing.getUserId());
        return taskRepository.save(updated);
    }

    public boolean deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            return false;
        }
        taskRepository.deleteById(id);
        return true;
    }
}
