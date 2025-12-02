package be.kdg.ipj3.tic_tac_toe.api;


public record AiRequestToString(String[][] boardState, String currentPlayer) {
}