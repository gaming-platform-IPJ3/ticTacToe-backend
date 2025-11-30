package be.kdg.ipj3.tic_tac_toe.api;

import java.util.UUID;

public record CreateGameDtoVsAi(UUID playerId,
                                String playerName,
                                UUID sessionId) {
}
