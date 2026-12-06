package cn.mszlu.learning.http;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiBehaviorTest {
    @Autowired TestRestTemplate http;
    @Test void healthRespondsThroughRealHttp() {
        var response = http.getForEntity("/health", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"status\":\"ok\"");
    }

    @Test void jsonBoundariesRejectInvalidInputAndKeepServing() {
        assertThat(post("{\"text\":\"hello\",\"ignored\":1}").getStatusCode()).isEqualTo(HttpStatus.OK);
        for (String input : new String[] {"{bad", "{\"text\":\" \"}", "{\"text\":1}",
                "{\"text\":\"one\",\"text\":\"two\"}", "{\"text\":\"ok\"} {}"}) {
            assertThat(post(input).getStatusCode()).as(input).isEqualTo(HttpStatus.BAD_REQUEST);
        }
        assertThat(post("{\"text\":\"" + "x".repeat(9000) + "\"}").getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        assertThat(http.getForEntity("/health", String.class).getStatusCode()).isEqualTo(HttpStatus.OK);
    }
    private ResponseEntity<String> post(String json) {
        var headers = new HttpHeaders();headers.setContentType(MediaType.APPLICATION_JSON);
        return http.exchange("/api/echo",HttpMethod.POST,new HttpEntity<>(json,headers),String.class);
    }
}
