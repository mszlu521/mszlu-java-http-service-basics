package cn.mszlu.learning.http;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class Stage0HandoffRuntimeTest {
    @Autowired
    TestRestTemplate http;

    @DynamicPropertySource
    static void loadStageZeroSnapshot(DynamicPropertyRegistry properties) {
        String configured = System.getProperty("stage0.handoff");
        properties.add("lesson.stage0-handoff", () -> configured == null || configured.isBlank()
                ? "src/test/resources/stage0-handoff.v1.json" : configured);
    }

    @Test
    void applicationServesImportedStageZeroFactsAndContinuesTheIdSequence() {
        TaskList.Task[] imported = http.getForObject("/api/tasks", TaskList.Task[].class);
        assertThat(imported).containsExactly(
                new TaskList.Task(1, "复习 HTTP 状态码", true),
                new TaskList.Task(2, "补一条回归测试", false));

        TaskList.Task created = http.postForObject("/api/tasks", new TaskController.CreateTaskRequest("迁移后新增"),
                TaskList.Task.class);
        assertThat(created).isEqualTo(new TaskList.Task(3, "迁移后新增", false));
    }
}
