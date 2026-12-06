package br.com.itau.TransacaoAPI;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TransactionHttpContractTest.FixedTime.class)
class TransactionHttpContractTest {
    private static final Instant NOW = Instant.parse("2026-06-05T18:00:00Z");
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @BeforeEach
    void clear() throws Exception {
        assertThat(request("DELETE", "/transacao", null).statusCode()).isEqualTo(200);
    }

    @Test
    void acceptsTransactionsExposesStatisticsAndClears() throws Exception {
        assertThat(post("12.50", NOW.minusSeconds(2)).statusCode()).isEqualTo(201);
        assertThat(post("17.50", NOW.minusSeconds(10)).statusCode()).isEqualTo(201);
        assertThat(post("99", NOW.minusSeconds(60)).statusCode()).isEqualTo(201);

        var response = request("GET", "/estatistica", null);
        assertThat(response.statusCode()).isEqualTo(200);
        var stats = json.readTree(response.body());
        assertThat(stats.path("count").asLong()).isEqualTo(2);
        assertThat(stats.path("sum").decimalValue()).isEqualByComparingTo("30.00");
        assertThat(stats.path("avg").decimalValue()).isEqualByComparingTo("15.00");
        assertThat(stats.path("min").decimalValue()).isEqualByComparingTo("12.50");
        assertThat(stats.path("max").decimalValue()).isEqualByComparingTo("17.50");
        clear();
        assertThat(json.readTree(request("GET", "/estatistica", null).body()).path("count").asLong()).isZero();
    }

    @Test
    void returnsTheOriginalStatusCodesForInvalidInput() throws Exception {
        var missing = request("POST", "/transacao", "{\"valor\": 10}");
        assertThat(missing.statusCode()).isEqualTo(400);
        assertThat(missing.body()).isEmpty();
        assertThat(request("POST", "/transacao", "{").statusCode()).isEqualTo(400);
        assertThat(post("-1", NOW).statusCode()).isEqualTo(422);
        assertThat(post("1", NOW.plusSeconds(1)).statusCode()).isEqualTo(422);
    }

    private HttpResponse<String> post(String amount, Instant time) throws Exception {
        return request("POST", "/transacao", "{\"valor\":" + amount + ",\"dataHora\":\"" + time + "\"}");
    }

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @TestConfiguration
    static class FixedTime {
        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }
}
