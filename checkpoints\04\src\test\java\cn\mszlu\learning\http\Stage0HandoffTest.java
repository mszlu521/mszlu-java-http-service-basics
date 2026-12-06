package cn.mszlu.learning.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Stage0HandoffTest {
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void stageZeroFactsSurviveLoadingIntoTheHttpDomain() throws IOException {
        String handoffPath = System.getProperty("stage0.handoff");
        Path path = handoffPath == null || handoffPath.isBlank()
                ? Path.of("src/test/resources/stage0-handoff.v1.json")
                : Path.of(handoffPath).toAbsolutePath().normalize();
        byte[] snapshotBytes = Files.readAllBytes(path);
        JsonNode original = json.readTree(snapshotBytes);
        TaskList tasks = Stage0HandoffLoader.load(path);

        assertThat(tasks.list()).hasSize(original.path("tasks").size());
        for (JsonNode item : original.path("tasks")) {
            assertThat(tasks.list()).contains(new TaskList.Task(item.path("id").asInt(),
                    item.path("title").asText(), item.path("done").asBoolean()));
        }
        int lastId = original.path("tasks").isEmpty() ? 0
                : original.path("tasks").get(original.path("tasks").size() - 1).path("id").asInt();
        assertThat(tasks.create("迁移后新增")).isEqualTo(new TaskList.Task(lastId + 1, "迁移后新增", false));
        assertThat(Files.readAllBytes(path)).isEqualTo(snapshotBytes);
    }

    @Test
    void loaderRejectsUnknownFieldsDuplicateKeysAndInvalidTaskFacts() throws IOException {
        byte[] fixture = Files.readAllBytes(Path.of("src/test/resources/stage0-handoff.v1.json"));
        Path invalid = Files.createTempFile("java-stage0-invalid-", ".json");
        try {
            for (String mutation : new String[] {
                    new String(fixture, java.nio.charset.StandardCharsets.UTF_8).replace("\"format\": \"json\"", "\"format\": \"json\", \"extra\": true"),
                    new String(fixture, java.nio.charset.StandardCharsets.UTF_8).replace("\"schemaVersion\": 1", "\"schemaVersion\": 1, \"schemaVersion\": 1"),
                    new String(fixture, java.nio.charset.StandardCharsets.UTF_8).replace("\"id\": 2", "\"id\": 1"),
                    new String(fixture, java.nio.charset.StandardCharsets.UTF_8).replace("\"done\": false", "\"done\": \"false\""),
                    new String(fixture, java.nio.charset.StandardCharsets.UTF_8).replace("\"schemaVersion\": 1", "\"schemaVersion\": 1.5"),
                    new String(fixture, java.nio.charset.StandardCharsets.UTF_8).replace("\"titleMaxUnicodeCodePoints\": 80", "\"titleMaxUnicodeCodePoints\": 80.5"),
                    new String(fixture, java.nio.charset.StandardCharsets.UTF_8) + " {}"
            }) {
                Files.writeString(invalid, mutation, java.nio.charset.StandardCharsets.UTF_8);
                assertThatThrownBy(() -> Stage0HandoffLoader.load(invalid))
                        .isInstanceOf(IllegalArgumentException.class);
                assertThat(Files.readString(invalid)).isEqualTo(mutation);
            }
        } finally {
            Files.deleteIfExists(invalid);
        }
    }

    @Test
    void malformedUtf8AndOversizedSnapshotAreRejectedWithoutRewrite() throws IOException {
        Path invalid = Files.createTempFile("java-stage0-bounded-", ".json");
        try {
            for (byte[] bytes : new byte[][] {new byte[] {(byte) 0xff}, new byte[64 * 1024 + 1]}) {
                Files.write(invalid, bytes);
                assertThatThrownBy(() -> Stage0HandoffLoader.load(invalid)).isInstanceOf(IllegalArgumentException.class);
                assertThat(Files.readAllBytes(invalid)).isEqualTo(bytes);
            }
        } finally {
            Files.deleteIfExists(invalid);
        }
    }
}
