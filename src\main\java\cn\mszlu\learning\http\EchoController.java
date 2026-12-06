package cn.mszlu.learning.http;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class EchoController {
    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("ok");
    }

    @PostMapping("/api/echo")
    public EchoResponse echo(@Valid @RequestBody EchoRequest request) {
        if (!UnicodeText.isWellFormed(request.text())) {
            throw new InvalidTextInputException();
        }
        return new EchoResponse(request.text());
    }

    @PostMapping("/api/ticket-preview")
    public TicketText ticketPreview(@RequestBody JsonNode request) {
        if (request == null || !request.isObject() || request.size() != 2
                || !request.has("subject") || !request.get("subject").isTextual()
                || !request.has("body") || !request.get("body").isTextual()) {
            throw new InvalidTextInputException();
        }

        String subject = request.get("subject").textValue().strip();
        String body = request.get("body").textValue().strip();
        if (!withinCodePoints(subject, 1, 160) || !withinCodePoints(body, 1, 800)) {
            throw new InvalidTextInputException();
        }
        return new TicketText(subject, body);
    }

    private static boolean withinCodePoints(String value, int min, int max) {
        int length = value.codePointCount(0, value.length());
        return length >= min && length <= max && UnicodeText.isWellFormed(value);
    }

    public record HealthResponse(String status) {}

    public record EchoRequest(@NotBlank @Size(max = 200) String text) {}

    public record EchoResponse(String text) {}

    public record TicketText(String subject, String body) {}
}
