package be.kdg.ipj3.tic_tac_toe.api;

import java.util.UUID;

public record CreateLocalGameRequest(
        String sessionId,
        String playerId,
        String playerName
) {
    // Helper methods for conversion
    public UUID getSessionIdAsUuid() {
        return UUID.fromString(sessionId);
    }

    public UUID getPlayerIdAsUuid() {
        return UUID.fromString(playerId);
    }
}
