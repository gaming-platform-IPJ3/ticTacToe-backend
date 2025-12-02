package be.kdg.ipj3.tic_tac_toe.api;

/**
 * AI Move Request volgens IAI contract
 *
 * Request naar: POST /api/tictactoe/ai-move
 *
 * boardState:
 *   - 1 = human player (X)
 *   - 0 = empty
 *   - -1 = AI player (O)
 *
 * currentPlayer:
 *   - "1" = human (X's turn)
 *   - "-1" = AI (O's turn)
 */
public record AiMoveRequest(
        int[][] boardState,
        String currentPlayer
) {}