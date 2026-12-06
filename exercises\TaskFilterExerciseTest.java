package cn.mszlu.learning.http;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaskFilterExerciseTest {
    @Test void selectsDonePendingAndAllWithoutChangingTheSource() {
        var tasks = new TaskList();
        tasks.create("复习 HTTP");
        tasks.create("复习 JSON");
        tasks.complete(1);
        var original = tasks.list();
        assertThat(TaskFilter.select(original, true)).containsExactly(original.get(0));
        assertThat(TaskFilter.select(original, false)).containsExactly(original.get(1));
        assertThat(TaskFilter.select(original, null)).containsExactlyElementsOf(original);
        assertThat(tasks.list()).containsExactlyElementsOf(original);
        assertThat(TaskFilter.select(java.util.List.of(), false)).isEmpty();
    }

    @Test void returnsAnImmutableSnapshotWhichDoesNotFollowLaterChanges() {
        var tasks = new TaskList();
        tasks.create("待办任务");
        var selected = TaskFilter.select(tasks.list(), false);
        assertThatThrownBy(() -> selected.clear()).isInstanceOf(UnsupportedOperationException.class);
        tasks.complete(1);
        tasks.create("后来添加");
        assertThat(selected).containsExactly(new TaskList.Task(1, "待办任务", false));
    }
}
