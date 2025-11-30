package be.kdg.ipj3.tic_tac_toe.application;

import be.kdg.ipj3.tic_tac_toe.domain.game.Game;
import be.kdg.ipj3.tic_tac_toe.domain.game.GameStatus;
import be.kdg.ipj3.tic_tac_toe.domain.game.SessionId;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;
import be.kdg.ipj3.tic_tac_toe.api.*;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
@Service
public class GameService {
    private final Map<UUID, Game> games = new HashMap<>();
    private final AiService aiService;

    
    public GameService(AiService aiService) {
        this.aiService = aiService;
    }


    public Game createGame(Player x, Player o, SessionId sessionId) {
        Game game = new Game(x, o,sessionId);
        games.put(game.getId().id(), game);
        return game;
    }


    public Game getGame(UUID id) {
        Game game = games.get(id);
        if (game == null) {
            throw new IllegalArgumentException("Game not found");
        }
        return game;
    }

    public Game makeMove(UUID id, PlayerId player, Position pos) {
        Game game = getGame(id);
        game.makeMove(player, pos);
        // After each move, send the AI payload
        sendAiUpdate(game);
        return game;
    }
    private void sendAiUpdate(Game game) {
        int[][] boardState = new int[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                var symbol = game.getBoard().getSymbolAt(new Position(r, c));
                boardState[r][c] = switch (symbol) {
                    case X -> 1;
                    case O -> -1;
                    case null -> 0;
                };
            }
        }

        // Compute current player & id
        PlayerSymbol next = game.getNextToMove();
        CurrentPlayer currentPlayer = new CurrentPlayer(
            (next == PlayerSymbol.X ? game.getPlayerXId() : game.getPlayerOId()).id(),
            next == PlayerSymbol.X ? "X" : "O"
        );

        // Turn number = filled cells + 1 if in progress, else filled cells
        int filled = 0;
        for (int[] row : boardState) {
            for (int cell : row) {
                if (cell != 0) filled++;
            }
        }
        int turnNumber = filled + (game.getStatus().isFinished() ? 0 : 1);

        // Legal actions: all empty cells
        var legalActions = new ArrayList<LegalAction>();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (boardState[r][c] == 0) {
                    legalActions.add(new LegalAction(r, c));
                }
            }
        }

        // Game status mapping
        String outcome = null;
        switch (game.getStatus()) {
            case X_WON -> outcome = "X_WON";
            case O_WON -> outcome = "O_WON";
            case DRAW -> outcome = "DRAW";
            case IN_PROGRESS -> outcome = null;
        }
        AiStatus aiStatus = new AiStatus(game.getStatus() == GameStatus.IN_PROGRESS, outcome);

        AiRequest request = new AiRequest(
                new BoardDimensions(3, 3),
                boardState,
                currentPlayer,
                turnNumber,
                legalActions,
                aiStatus
        );

        try {
            aiService.requestAiMove(request);
        } catch (Exception e) {
            // Swallow or log as needed; keeping it simple here
        }
    }

}
