package be.kdg.ipj3.tic_tac_toe.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Service
public class PlatformClient {
    private final RestClient restClient;

    public PlatformClient(RestClient.Builder builder,
                          @Value("${platform.url}") String baseUrl,
                          @Value("${game.registration.api-key}") String apiKey) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .defaultHeader("X-API-Key", apiKey)
                .build();
    }

    public void closeSession(UUID sessionId) {
        restClient.put()
                .uri("/api/sessions/{sessionId}/finish", sessionId)
                .retrieve()
                .body(Void.class);
    }
}