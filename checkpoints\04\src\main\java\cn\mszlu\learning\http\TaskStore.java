package cn.mszlu.learning.http;

import java.util.List;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TaskStore {
    private final TaskList tasks;

    public TaskStore(@Value("${lesson.stage0-handoff:}") String handoffPath) {
        tasks = handoffPath.isBlank() ? new TaskList() : Stage0HandoffLoader.load(Path.of(handoffPath));
    }

    public synchronized TaskList.Task create(String rawTitle) {
        return tasks.create(rawTitle);
    }

    public synchronized List<TaskList.Task> list() {
        return tasks.list();
    }

    public synchronized TaskList.Task complete(int id) {
        if (id < 1) {
            throw new IllegalArgumentException("id must be positive");
        }
        if (tasks.list().stream().noneMatch(task -> task.id() == id)) {
            throw new TaskNotFoundException();
        }
        return tasks.complete(id);
    }
}
