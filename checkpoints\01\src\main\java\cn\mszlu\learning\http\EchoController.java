package cn.mszlu.learning.http;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class EchoController {
    @GetMapping("/health")
    public HealthResponse health() { return new HealthResponse("ok"); }
    public record HealthResponse(String status) {}
}
