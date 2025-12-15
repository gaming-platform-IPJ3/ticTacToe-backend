package be.kdg.ipj3.tic_tac_toe.api;

import java.util.UUID;

public record CreateOnlineGameRequest(
        String sessionId,
        String playerXId,  // First player (host)
        String playerOId   // Second player (guest)
) {
    public UUID getSessionIdAsUuid() {
        return UUID.fromString(sessionId);
    }

    public UUID getPlayerXIdAsUuid() {
        return UUID.fromString(playerXId);
    }

    public UUID getPlayerOIdAsUuid() {
        return UUID.fromString(playerOId);
    }
}