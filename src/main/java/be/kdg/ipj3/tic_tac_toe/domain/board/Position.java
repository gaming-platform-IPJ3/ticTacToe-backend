package be.kdg.ipj3.tic_tac_toe.domain.board;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record Position(int row, int col) {
    public Position {
        if (row < 0 || row > 2 || col < 0 || col > 2) {
            throw new IllegalArgumentException("Position must be within 0–2");
        }
    }
}
