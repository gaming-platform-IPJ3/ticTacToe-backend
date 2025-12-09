package be.kdg.ipj3.tic_tac_toe.domain.board;

import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;
import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public class Board {
    private final PlayerSymbol[][] cells;

    private Board(PlayerSymbol[][] cells) {
        this.cells = cells;
    }

    public static Board empty() {
        return new Board(new PlayerSymbol[3][3]);
    }

    public PlayerSymbol get(Position pos) {
        return cells[pos.row()][pos.col()];
    }

    public Board placeSymbol(PlayerSymbol symbol, Position position) {
        if (cells[position.row()][position.col()] != null) {
            throw new IllegalMoveException("Cell already taken");
        }
        PlayerSymbol[][] copy = copyCells();
        copy[position.row()][position.col()] = symbol;
        return new Board(copy);
    }

    private PlayerSymbol[][] copyCells() {
        PlayerSymbol[][] copy = new PlayerSymbol[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                copy[r][c] = cells[r][c];
            }
        }
        return copy;
    }

    public boolean isFull() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (cells[r][c] == null) return false;
            }
        }
        return true;
    }

    public boolean hasWinner(PlayerSymbol symbol) {

        for (int r = 0; r < 3; r++) {
            if (cells[r][0] == symbol && cells[r][1] == symbol && cells[r][2] == symbol) return true;
        }

        for (int c = 0; c < 3; c++) {
            if (cells[0][c] == symbol && cells[1][c] == symbol && cells[2][c] == symbol) return true;
        }


        return isDiagonalWin(symbol);
    }

    public PlayerSymbol getSymbolAt(Position pos) {
        return cells[pos.row()][pos.col()];
    }

    public boolean isDiagonalWin(PlayerSymbol symbol) {
        boolean mainDiagonal = cells[0][0] == symbol &&
                cells[1][1] == symbol &&
                cells[2][2] == symbol;

        boolean antiDiagonal = cells[0][2] == symbol &&
                cells[1][1] == symbol &&
                cells[2][0] == symbol;

        return mainDiagonal || antiDiagonal;
    }
    public int countEmptySquares() {
        int count = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (cells[row][col] == null) {
                    count++;
                }
            }
        }
        return count;
    }
}

