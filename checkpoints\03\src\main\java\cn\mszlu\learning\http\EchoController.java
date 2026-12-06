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

    public record HealthResponse(String status) {}

    public record EchoRequest(@NotBlank @Size(max = 200) String text) {}

    public record EchoResponse(String text) {}

}
