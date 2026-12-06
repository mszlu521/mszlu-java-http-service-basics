package cn.mszlu.learning.http;

import java.util.List;

public final class TaskFilter {
    private TaskFilter() {}

    public static List<TaskList.Task> select(List<TaskList.Task> source, Boolean done) {
        return source.stream().filter(task -> done == null || task.done() == done).toList();
    }
}
