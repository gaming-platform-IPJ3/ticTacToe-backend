package be.kdg.ipj3.tic_tac_toe.api;

import java.util.UUID;

public record MoveRequest(UUID playerId, int row, int col) {
}
