package be.kdg.ipj3.tic_tac_toe.api;

import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * BETERE Fake AI met basis strategie (win, block, center, corner)
 * Gebruik deze voor meer realistische testen!
 */
@RestController
//@RequestMapping("/api/tictactoe")
@Slf4j
public class SmartFakeAiController {

    @PostMapping("/ai-move")
    public AiMoveResponse getAiMove(@RequestBody AiMoveRequest request) {
        log.info("🤖 Smart Fake AI received request");

        int[][] board = request.boardState();
        int aiPlayer = Integer.parseInt(request.currentPlayer());
        int opponent = -aiPlayer;

        // Strategie:
        // 1. Win if possible
        Position winMove = findWinningMove(board, aiPlayer);
        if (winMove != null) {
            log.info("🎯 AI found winning move!");
            return createResponse(winMove);
        }

        // 2. Block opponent's winning move
        Position blockMove = findWinningMove(board, opponent);
        if (blockMove != null) {
            log.info("🛡️ AI blocking opponent's winning move!");
            return createResponse(blockMove);
        }

        // 3. Take center if available
        if (board[1][1] == 0) {
            log.info("🎯 AI taking center");
            return createResponse(new Position(1, 1));
        }

        // 4. Take a corner
        List<Position> corners = List.of(
                new Position(0, 0), new Position(0, 2),
                new Position(2, 0), new Position(2, 2)
        );
        for (Position corner : corners) {
            if (board[corner.row()][corner.col()] == 0) {
                log.info("🎯 AI taking corner");
                return createResponse(corner);
            }
        }

        // 5. Take any available position
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == 0) {
                    log.info("🎯 AI taking available position");
                    return createResponse(new Position(r, c));
                }
            }
        }

        throw new IllegalStateException("No moves available");
    }

    private Position findWinningMove(int[][] board, int player) {
        // Check all possible positions
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == 0) {
                    // Try this move
                    board[r][c] = player;
                    boolean isWin = checkWin(board, player);
                    board[r][c] = 0; // Undo

                    if (isWin) {
                        return new Position(r, c);
                    }
                }
            }
        }
        return null;
    }

    private boolean checkWin(int[][] board, int player) {
        // Check rows
        for (int r = 0; r < 3; r++) {
            if (board[r][0] == player && board[r][1] == player && board[r][2] == player) {
                return true;
            }
        }

        // Check columns
        for (int c = 0; c < 3; c++) {
            if (board[0][c] == player && board[1][c] == player && board[2][c] == player) {
                return true;
            }
        }

        // Check diagonals
        if (board[0][0] == player && board[1][1] == player && board[2][2] == player) {
            return true;
        }
        if (board[0][2] == player && board[1][1] == player && board[2][0] == player) {
            return true;
        }

        return false;
    }

    private AiMoveResponse createResponse(Position pos) {
        int bestMove = pos.row() * 3 + pos.col();
        log.info("✅ Smart AI chose position ({}, {}) = move {}",
                pos.row(), pos.col(), bestMove);
        return new AiMoveResponse(bestMove, pos.row(), pos.col());
    }

    private record Position(int row, int col) {}
}