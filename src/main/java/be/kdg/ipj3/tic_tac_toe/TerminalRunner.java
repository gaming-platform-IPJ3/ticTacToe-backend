package be.kdg.ipj3.tic_tac_toe;

import be.kdg.ipj3.tic_tac_toe.domain.board.Board;
import be.kdg.ipj3.tic_tac_toe.domain.board.IllegalMoveException;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.game.Game;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerType;

import java.util.Scanner;
import java.util.UUID;

//test in terminal Game
public class TerminalRunner {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Player playerX = new Player(new PlayerId(UUID.randomUUID()),"am", PlayerType.HUMAN);
        Player playerO = new Player(new PlayerId(UUID.randomUUID()),"aamm", PlayerType.HUMAN);

        Game game = new Game(playerX, playerO);

        System.out.println("=== TIC TAC TOE TERMINAL ===");
        printBoard(game.getBoard());

        while (!game.getStatus().isFinished()) {
            System.out.println("\nBeurt van: " + game.getNextToMove());
            System.out.print("Geef row (0-2): ");
            int row = scanner.nextInt();
            System.out.print("Geef col (0-2): ");
            int col = scanner.nextInt();

            try {
                game.makeMove(
                        game.getNextToMove() == PlayerSymbol.X ? playerX.getId() : playerO.getId(),
                        new Position(row, col)
                );
            } catch (IllegalMoveException e) {
                System.out.println("❌ " + e.getMessage());
                continue;
            }

            printBoard(game.getBoard());
        }

        System.out.println("\n=== GAME OVER ===");
        System.out.println("Resultaat: " + game.getStatus());
    }

    private static void printBoard(Board board) {
        System.out.println("\nBoard:");
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                PlayerSymbol symbol = board.get(new Position(r, c));
                System.out.print(" " + (symbol == null ? "." : symbol));
            }
            System.out.println();
        }
    }
}
