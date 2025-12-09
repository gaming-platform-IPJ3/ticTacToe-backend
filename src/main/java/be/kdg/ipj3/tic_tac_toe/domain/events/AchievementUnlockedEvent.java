package be.kdg.ipj3.tic_tac_toe.domain.events;

import be.kdg.ipj3.tic_tac_toe.domain.game.Achievement;
import be.kdg.ipj3.tic_tac_toe.domain.game.GameId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;
import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record AchievementUnlockedEvent(
        GameId gameId,
        PlayerSymbol winner,
        Achievement achievement
) {}
