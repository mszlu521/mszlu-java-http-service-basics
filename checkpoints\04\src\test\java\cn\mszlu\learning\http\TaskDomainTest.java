package cn.mszlu.learning.http;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaskDomainTest {
    @Test
    void invalidInputDoesNotConsumeAnId() {
        TaskList tasks = new TaskList();
        tasks.create("first");
        for (String title : new String[] {" ", "😀".repeat(81), "bad\nline"}) {
            assertThatThrownBy(() -> tasks.create(title)).isInstanceOf(IllegalArgumentException.class);
        }
        assertThat(tasks.create("next").id()).isEqualTo(2);
    }

    @Test
    void completedStateIsIdempotentAndOldListIsAnImmutableSnapshot() {
        TaskList tasks = new TaskList();
        tasks.create("first");
        tasks.create("second");
        var before = tasks.list();
        tasks.complete(1);
        tasks.complete(1);
        assertThat(tasks.list()).containsExactly(new TaskList.Task(1, "first", true), new TaskList.Task(2, "second", false));
        assertThat(before.getFirst().done()).isFalse();
        assertThatThrownBy(() -> before.clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void fullListRejectsThe101stItemWithoutChangingExistingTasks() {
        TaskList tasks = new TaskList();
        for (int index = 0; index < TaskList.MAX_TASKS; index++) {
            tasks.create("task " + index);
        }
        var before = tasks.list();
        assertThatThrownBy(() -> tasks.create("overflow")).isInstanceOf(IllegalArgumentException.class);
        assertThat(tasks.list()).isEqualTo(before);
    }
}
