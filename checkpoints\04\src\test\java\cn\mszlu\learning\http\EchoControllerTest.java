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
class EchoControllerTest {
    @org.springframework.boot.test.web.server.LocalServerPort
    int port;
    @Autowired
    TestRestTemplate http;

    @Test
    void healthReturnsJsonFromTheRunningServer() {
        ResponseEntity<String> response = http.getForEntity("/health", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
        assertThat(response.getBody()).contains("\"status\":\"ok\"");
    }

    @Test
    void validJsonReturnsOnlyTheDeclaredResponseField() {
        ResponseEntity<String> response = post("{\"text\":\"hello\",\"ignored\":\"value\"}");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"text\":\"hello\"");
        assertThat(response.getBody()).doesNotContain("ignored");
    }

    @Test
    void malformedAndInvalidRequestsReturnClientErrorsAndServerStaysAvailable() {
        ResponseEntity<String> malformed = post("{bad json");
        ResponseEntity<String> blank = post("{\"text\":\" \"}");
        ResponseEntity<String> tooLong = post("{\"text\":\"" + "x".repeat(201) + "\"}");

        assertThat(malformed.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(malformed.getBody()).contains("invalid_json");
        assertThat(blank.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(blank.getBody()).contains("invalid_request");
        assertThat(tooLong.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(http.getForEntity("/health", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void unknownPathReturnsNotFound() {
        assertThat(http.getForEntity("/missing", String.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void jsonParsingRejectsDuplicateTrailingCoercedAndBrokenUnicodeInput() {
        for (String input : new String[] {
                "{\"text\":\"first\",\"text\":\"second\"}",
                "{\"text\":\"first\"} {\"text\":\"second\"}",
                "{\"text\":1}", "{\"text\":true}",
                "{\"text\":\"\\ud800\"}"}) {
            assertThat(post(input).getStatusCode()).as("input: %s", input).isEqualTo(HttpStatus.BAD_REQUEST);
        }
        assertThat(post("{\"text\":\"" + "😀".repeat(100) + "\"}").getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(post("{\"text\":\"" + "😀".repeat(101) + "\"}").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(http.getForEntity("/health", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void declaredAndChunkedOversizedBodiesAreRejectedWithoutGrowingTaskState() throws Exception {
        String before = http.getForObject("/api/tasks", String.class);
        byte[] bytes = ("{\"title\":\"" + "x".repeat(9000) + "\"}").getBytes(java.nio.charset.StandardCharsets.UTF_8);
        try (var client = java.net.http.HttpClient.newBuilder().version(java.net.http.HttpClient.Version.HTTP_1_1).build()) {
            for (var publisher : java.util.List.of(java.net.http.HttpRequest.BodyPublishers.ofByteArray(bytes),
                    java.net.http.HttpRequest.BodyPublishers.ofInputStream(() -> new java.io.ByteArrayInputStream(bytes)))) {
                var request = java.net.http.HttpRequest.newBuilder(java.net.URI.create("http://127.0.0.1:" + port + "/api/tasks"))
                        .timeout(java.time.Duration.ofSeconds(5)).header("Content-Type", "application/json")
                        .POST(publisher).build();
                var response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
                assertThat(response.statusCode()).isEqualTo(413);
                assertThat(response.body()).contains("request_too_large");
            }
        }
        assertThat(http.getForObject("/api/tasks", String.class)).isEqualTo(before);
        assertThat(http.getForEntity("/health", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    private ResponseEntity<String> post(String json) {
        return postTo("/api/echo", json);
    }

    private ResponseEntity<String> postTicketPreview(String json) {
        return postTo("/api/ticket-preview", json);
    }

    private ResponseEntity<String> postTo(String path, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return http.exchange(path, HttpMethod.POST, new HttpEntity<>(json, headers), String.class);
    }
}
