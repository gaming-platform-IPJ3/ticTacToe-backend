package be.kdg.ipj3.tic_tac_toe.api;

import java.util.UUID;

public record CreateOnlineGameRequest(
        UUID sessionId,
        UUID playerXId,
        UUID playerOId
) {
}