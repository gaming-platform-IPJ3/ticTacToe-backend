package be.kdg.ipj3.tic_tac_toe.api;

import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.game.Game;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;

public record GameDto(
        int[][] board,
        int player,
        String status,
        int winner,
        String playerXId,
        String playerOId
) {
    public static GameDto from(Game game) {
        int[][] grid = new int[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                var symbol = game.getBoard().getSymbolAt(new Position(r, c));
                grid[r][c] = switch (symbol) {
                    case X -> 1;
                    case O -> -1;
                    case null -> 0;
                };
            }
        }

        int currentPlayer = (game.getNextToMove() == PlayerSymbol.X) ? 1 : -1;
        int winnerEncoded = switch (game.getStatus()) {
            case X_WON -> 1;
            case O_WON -> -1;
            default -> 0;
        };

        return new GameDto(
                grid,
                currentPlayer,
                game.getStatus().name(),
                winnerEncoded,
                game.getPlayerX().id().toString(),
                game.getPlayerO().id().toString()
        );
    }
}