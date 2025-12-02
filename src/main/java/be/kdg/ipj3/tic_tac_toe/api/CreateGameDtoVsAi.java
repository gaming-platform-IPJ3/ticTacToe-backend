package be.kdg.ipj3.tic_tac_toe.api;

import java.util.UUID;

public record CreateGameDtoVsAi(
        String sessionId,
        String playerId,
        String playerName
) {
    public UUID getPlayerIdAsUuid() {
        return UUID.fromString(playerId);
    }

    public UUID getSessionIdAsUuid() {
        return UUID.fromString(sessionId);
    }
}
