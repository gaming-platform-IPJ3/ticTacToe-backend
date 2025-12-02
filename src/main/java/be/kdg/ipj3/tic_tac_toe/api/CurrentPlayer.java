package be.kdg.ipj3.tic_tac_toe.api;

import java.util.UUID;

public record CurrentPlayer(UUID playerId, String symbol) {}
