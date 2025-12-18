package be.kdg.ipj3.tic_tac_toe.infrastructure;

import be.kdg.ipj3.tic_tac_toe.api.CreateAchievementRequestDto;
import be.kdg.ipj3.tic_tac_toe.api.GameRegistrationDto;
import be.kdg.ipj3.tic_tac_toe.domain.game.Achievement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@Slf4j
public class GameRegistrationService implements ApplicationListener<ApplicationReadyEvent> {

    @Value("${platform.url}")
    private String platformUrl;

    @Value("${game.backend.url}")
    private String gameBackendUrl;

    @Value("${game.frontend.url}")
    private String gameFrontendUrl;

    @Value("${game.registration.api-key}")
    private String apiKey;

    @Value("${platform.registration.retry.interval:5000}")
    private long retryInterval;

    private final RestClient restClient;

    public GameRegistrationService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        log.info("Application ready - attempting to register with platform...");
        log.info("Platform URL: {}", platformUrl);
        log.info("Game Backend URL: {}", gameBackendUrl);
        log.info("Game Frontend URL: {}", gameFrontendUrl);

        new Thread(() -> {
            int maxRetries = 10;
            int attempt = 0;

            while (attempt < maxRetries) {
                attempt++;
                try {
                    log.info("📡 Registration attempt {}/{}", attempt, maxRetries);
                    registerWithPlatform();
                    registerAchievementsWithPlatform();
                    log.info("✅ Successfully registered with platform!");
                    return; // Success - exit thread
                } catch (Exception e) {
                    log.warn("⚠️  Registration attempt {}/{} failed: {}", attempt, maxRetries, e.getMessage());

                    if (attempt >= maxRetries) {
                        log.error("❌ Failed to register after {} attempts", maxRetries);
                        log.error("⚠️  Game will run independently. Platform features may be unavailable.");
                        log.debug("Registration error details", e);
                        return;
                    }

                    try {
                        log.info("⏳ Waiting {}ms before retry...", retryInterval);
                        Thread.sleep(retryInterval);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        log.error("Registration retry interrupted", ie);
                        return;
                    }
                }
            }
        }).start();
    }

    private void registerWithPlatform() {
        GameRegistrationDto registration = GameRegistrationDto.builder()
                .id(UUID.randomUUID().toString())
                .name("Tic Tac Toe")
                .category("Strategy")
                .players("2")
                .imageUrl("https://upload.wikimedia.org/wikipedia/commons/3/32/Tic_tac_toe.svg")
                .description("Classic 3x3 grid game where players try to get three in a row")
                .backendUrl(gameBackendUrl)
                .frontendUrl(gameFrontendUrl)
                .price(new BigDecimal(67.67))
                .hasAiMode(true)
                .build();

        String registrationEndpoint = platformUrl + "/api/games/register";
        log.info("Registering with platform at: {}", registrationEndpoint);
        log.info("   Game Frontend URL: {}", gameFrontendUrl);
        log.info("   Game Backend URL: {}", gameBackendUrl);

        restClient.post()
                .uri(registrationEndpoint)
                .header("X-API-Key", apiKey)
                .body(registration)
                .retrieve()
                .toBodilessEntity();

        log.info("✅ Successfully registered Tic-Tac-Toe with platform");
        log.info("   Game ID: {}", registration.getId());
        log.info("   URL that platform will use: {}", registration.getFrontendUrl());
    }

    private void registerAchievementsWithPlatform() {
        String endpoint = platformUrl + "/api/achievement/register";

        for (Achievement achievement : Achievement.values()) {
            CreateAchievementRequestDto request =
                    new CreateAchievementRequestDto(
                            "Tic Tac Toe",
                            achievement.name(),
                            achievement.getDescription(),
                            achievement.getPoints()
                    );

            log.info("Registering achievement: {}", achievement.name());

            restClient.post()
                    .uri(endpoint)
                    .header("X-API-Key", apiKey)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        }

        log.info("✅ All achievements registered with platform");
    }
}