package cn.mszlu.learning.http;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Set;

final class Stage0HandoffLoader {
    private static final int MAX_BYTES = 64 * 1024;
    private static final ObjectMapper JSON = new ObjectMapper(JsonFactory.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .build()).enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    private Stage0HandoffLoader() {}

    static TaskList load(Path path) {
        try {
            byte[] bytes;
            try (InputStream input = Files.newInputStream(path)) {
                bytes = input.readNBytes(MAX_BYTES + 1);
            }
            if (bytes.length > MAX_BYTES) {
                throw new IllegalArgumentException("stage 0 handoff exceeds 64 KiB");
            }
            String text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
            JsonNode root = JSON.readTree(text);
            requireFields(root, Set.of("schemaVersion", "producer", "consumer", "taskContract", "tasks"));
            if (!root.path("schemaVersion").isIntegralNumber()
                    || !root.path("schemaVersion").canConvertToInt() || root.path("schemaVersion").intValue() != 1) {
                throw new IllegalArgumentException("unsupported stage 0 handoff version");
            }
            requireFields(root.path("producer"), Set.of("course", "artifact", "format"));
            if (!"java-task-foundations".equals(root.path("producer").path("course").asText())
                    || !"study-task-list".equals(root.path("producer").path("artifact").asText())
                    || !"json".equals(root.path("producer").path("format").asText())) {
                throw new IllegalArgumentException("unsupported stage 0 handoff producer");
            }
            requireFields(root.path("consumer"), Set.of("course", "fixture"));
            if (!"java-http-service-basics".equals(root.path("consumer").path("course").asText())
                    || !"src/test/resources/stage0-handoff.v1.json".equals(root.path("consumer").path("fixture").asText())) {
                throw new IllegalArgumentException("unsupported stage 0 handoff consumer");
            }
            requireFields(root.path("taskContract"), Set.of("id", "titleMaxUnicodeCodePoints", "stateField", "stateType"));
            JsonNode contract = root.path("taskContract");
            if (!"positive unique integer".equals(contract.path("id").asText())
                    || !contract.path("titleMaxUnicodeCodePoints").isIntegralNumber()
                    || !contract.path("titleMaxUnicodeCodePoints").canConvertToInt()
                    || contract.path("titleMaxUnicodeCodePoints").intValue() != TaskList.MAX_TITLE_CODE_POINTS
                    || !"done".equals(contract.path("stateField").asText())
                    || !"boolean".equals(contract.path("stateType").asText())) {
                throw new IllegalArgumentException("unsupported stage 0 task contract");
            }
            JsonNode sourceTasks = root.path("tasks");
            if (!sourceTasks.isArray() || sourceTasks.size() > TaskList.MAX_TASKS) {
                throw new IllegalArgumentException("stage 0 handoff tasks must be an array of at most 100 items");
            }
            TaskList tasks = new TaskList();
            for (JsonNode item : sourceTasks) {
                requireFields(item, Set.of("id", "title", "done"));
                JsonNode id = item.path("id");
                JsonNode title = item.path("title");
                JsonNode done = item.path("done");
                if (!id.isIntegralNumber() || !id.canConvertToInt() || !title.isTextual() || !done.isBoolean()) {
                    throw new IllegalArgumentException("stage 0 handoff task has an invalid field type");
                }
                String textTitle = title.textValue();
                if (!textTitle.equals(textTitle.strip()) || !UnicodeText.isWellFormed(textTitle)) {
                    throw new IllegalArgumentException("stage 0 title must be normalized Unicode text");
                }
                TaskList.Task created = tasks.create(title.textValue());
                if (created.id() != id.intValue()) {
                    throw new IllegalArgumentException("stage 0 task IDs must be unique and sequential");
                }
                if (done.booleanValue()) {
                    tasks.complete(created.id());
                }
            }
            return tasks;
        } catch (CharacterCodingException error) {
            throw new IllegalArgumentException("stage 0 handoff is not valid UTF-8", error);
        } catch (IOException error) {
            throw new IllegalArgumentException("cannot read stage 0 handoff", error);
        }
    }

    private static void requireFields(JsonNode value, Set<String> expected) {
        if (value == null || !value.isObject()) {
            throw new IllegalArgumentException("stage 0 handoff contains an invalid object");
        }
        Set<String> actual = new java.util.HashSet<>();
        Iterator<String> names = value.fieldNames();
        names.forEachRemaining(actual::add);
        if (!actual.equals(expected)) {
            throw new IllegalArgumentException("stage 0 handoff contains missing or unknown fields");
        }
    }
}
