package be.kdg.ipj3.tic_tac_toe.api;

public record AiMoveResponse(int best_move, int row, int col) {}