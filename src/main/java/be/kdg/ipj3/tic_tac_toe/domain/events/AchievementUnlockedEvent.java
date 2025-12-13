package be.kdg.ipj3.tic_tac_toe.domain.events;

import be.kdg.ipj3.tic_tac_toe.domain.game.Achievement;

import org.jmolecules.ddd.annotation.ValueObject;

import java.time.LocalDateTime;
import java.util.UUID;

@ValueObject
public record AchievementUnlockedEvent(
        UUID sessionId,
        UUID winner,
        Achievement achievement,
        LocalDateTime unlockedAt

) {}
