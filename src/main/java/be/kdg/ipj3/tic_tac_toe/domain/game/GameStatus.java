package be.kdg.ipj3.tic_tac_toe.domain.game;

public enum GameStatus {
    IN_PROGRESS,
    X_WON,
    O_WON,
    DRAW;

    public boolean isFinished() {
        return this == X_WON || this == O_WON || this == DRAW;
    }
}
