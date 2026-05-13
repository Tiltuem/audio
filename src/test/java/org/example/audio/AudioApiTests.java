package org.example.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AudioApiTests {

    @LocalServerPort
    private int port;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void userCanRegisterListAudioAndSaveResult() throws Exception {
        String username = "tester_" + System.nanoTime();

        HttpResponse<String> register = send(post("/api/auth/register", """
                {"username":"%s","password":"secret123"}
                """.formatted(username)));

        assertThat(register.statusCode()).isEqualTo(201);

        String authHeader = basicAuth(username, "secret123");
        HttpResponse<String> audio = send(get("/api/audio", authHeader));

        assertThat(audio.statusCode()).isEqualTo(200);
        assertThat(audio.body()).contains("synthetic");

        String firstAudioId = audio.body().replaceFirst(".*?\"id\":(\\d+).*", "$1");
        HttpResponse<String> createdResult = send(post("/api/results", authHeader, """
                {"audioFileId":%s,"rating":5,"equipmentConfig":"PC -> USB DAC -> headphones"}
                """.formatted(firstAudioId)));

        assertThat(createdResult.statusCode()).isEqualTo(201);

        HttpResponse<String> results = send(get("/api/results", authHeader));

        assertThat(results.statusCode()).isEqualTo(200);
        assertThat(results.body()).contains("\"rating\":5");
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest get(String path, String authHeader) {
        return request(path)
                .header("Authorization", authHeader)
                .GET()
                .build();
    }

    private HttpRequest post(String path, String body) {
        return post(path, null, body);
    }

    private HttpRequest post(String path, String authHeader, String body) {
        HttpRequest.Builder builder = request(path)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (authHeader != null) {
            builder.header("Authorization", authHeader);
        }
        return builder.build();
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
    }

    private static String basicAuth(String username, String password) {
        String token = Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }
}
