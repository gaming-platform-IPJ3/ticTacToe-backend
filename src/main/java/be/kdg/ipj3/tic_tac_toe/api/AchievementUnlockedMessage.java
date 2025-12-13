package be.kdg.ipj3.tic_tac_toe.api;

import java.time.LocalDateTime;
import java.util.UUID;

public record AchievementUnlockedMessage(
        String gameName,
        UUID sessionId,
        UUID winnerId,
        String achievementCode,
        LocalDateTime unlockedAt
) {}