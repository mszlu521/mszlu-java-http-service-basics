package cn.mszlu.learning.http;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskStore tasks;

    public TaskController(TaskStore tasks) {
        this.tasks = tasks;
    }

    @GetMapping
    public List<TaskList.Task> list() {
        return tasks.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskList.Task create(@Valid @RequestBody CreateTaskRequest request) {
        if (!UnicodeText.isWellFormed(request.title())) {
            throw new IllegalArgumentException("title must be well-formed Unicode text");
        }
        return tasks.create(request.title());
    }

    @PatchMapping("/{id}/complete")
    public TaskList.Task complete(@PathVariable int id) {
        return tasks.complete(id);
    }

    public record CreateTaskRequest(@NotNull String title) {}
}
