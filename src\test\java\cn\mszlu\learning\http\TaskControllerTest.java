package cn.mszlu.learning.http;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskControllerTest {
    @Autowired
    TestRestTemplate http;

    @Test
    void taskCliRulesContinueThroughCreateListAndCompleteHttpRequests() {
        ResponseEntity<TaskList.Task> created = post("{\"title\":\"  学习 Java  \"}");

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).isNotNull();
        assertThat(created.getBody().title()).isEqualTo("学习 Java");
        assertThat(created.getBody().done()).isFalse();

        int id = created.getBody().id();
        ResponseEntity<TaskList.Task[]> listed = http.getForEntity("/api/tasks", TaskList.Task[].class);
        assertThat(listed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listed.getBody()).contains(created.getBody());

        ResponseEntity<TaskList.Task> completed = http.exchange(
                "/api/tasks/" + id + "/complete", HttpMethod.PATCH, HttpEntity.EMPTY, TaskList.Task.class);
        assertThat(completed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(completed.getBody()).isEqualTo(new TaskList.Task(id, "学习 Java", true));
    }

    @Test
    void invalidTitleDoesNotCreateATaskAndUnknownIdIsNotFound() {
        ResponseEntity<TaskList.Task> beforeInvalid = post("{\"title\":\"first valid\"}");
        ResponseEntity<String> blank = post("{\"title\":\"  \"}", String.class);
        ResponseEntity<String> tooLong = post("{\"title\":\"" + "😀".repeat(81) + "\"}", String.class);
        ResponseEntity<TaskList.Task> afterInvalid = post("{\"title\":\"next valid\"}");
        ResponseEntity<String> malformedId = http.exchange(
                "/api/tasks/not-an-id/complete", HttpMethod.PATCH, HttpEntity.EMPTY, String.class);
        ResponseEntity<String> missing = http.exchange(
                "/api/tasks/2147483647/complete", HttpMethod.PATCH, HttpEntity.EMPTY, String.class);

        assertThat(beforeInvalid.getBody()).isNotNull();
        assertThat(afterInvalid.getBody()).isNotNull();
        assertThat(afterInvalid.getBody().id()).isEqualTo(beforeInvalid.getBody().id() + 1);
        assertThat(blank.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(tooLong.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(malformedId.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(missing.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(missing.getBody()).contains("task_not_found");
    }

    private ResponseEntity<TaskList.Task> post(String json) {
        return post(json, TaskList.Task.class);
    }

    private <T> ResponseEntity<T> post(String json, Class<T> responseType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return http.exchange("/api/tasks", HttpMethod.POST, new HttpEntity<>(json, headers), responseType);
    }
}
