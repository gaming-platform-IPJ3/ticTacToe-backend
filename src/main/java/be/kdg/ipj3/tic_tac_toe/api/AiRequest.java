package be.kdg.ipj3.tic_tac_toe.api;

import java.util.List;

public record AiRequest(BoardDimensions boardDimensions,
                        int[][] boardState,
                        CurrentPlayer currentPlayer,
                        int turnNumber,
                        List<LegalAction> legalActions,
                        GameStatusDto gameStatus) {
}

