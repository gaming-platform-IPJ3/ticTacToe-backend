package be.kdg.ipj3.tic_tac_toe.domain.board;

public class IllegalMoveException extends RuntimeException {
    public IllegalMoveException(String message) {
        super(message);
    }
}
