package be.kdg.ipj3.tic_tac_toe.application;

import be.kdg.ipj3.tic_tac_toe.api.AiMoveRequest;
import be.kdg.ipj3.tic_tac_toe.api.AiMoveResponse;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.game.*;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Slf4j
@Service
public class GameService {

    private final GameRepository gameRepository;
    private final RestTemplate restTemplate;

    @Value("${ai.service.url:http://localhost:8081}")
    private String aiServiceUrl;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
        this.restTemplate = new RestTemplate();
    }

    public Game createGame(Player x, Player o, SessionId sessionId) {
        var existingGames = gameRepository.findBySessionIdAndPlayerId(
                sessionId.uuid(),
                x.getId().id()
        );

        existingGames.ifPresent(existingGame -> {
            if (!existingGame.getStatus().isFinished()) {
                log.info("🔄 Closing existing active game for session {}", sessionId.uuid());
                existingGame.close();
                gameRepository.save(existingGame);
            }
        });

        Game game = new Game(x, o, sessionId);
        gameRepository.save(game);

        log.info("✅ Game created: id={}, playerX={}, playerO={}, aiMode={}",
                game.getId().id(), x.getId().id(), o.getId().id(), o.getType() == PlayerType.AI);

        // Als AI speelt als X (begint), maak direct een AI move
        if (game.isAiMode() && o.getType() == PlayerType.AI && game.getNextToMove() == PlayerSymbol.X) {
            game = makeAiMove(game);
        }
        return game;
    }

    public Game getGame(UUID id) {
        Game game = gameRepository.findById(new GameId(id));
        if (game == null) {
            throw new IllegalArgumentException("Game not found: " + id);
        }
        return game;
    }

    public Game makeMove(UUID id, PlayerId player, Position pos) {
        Game game = getGame(id);

        game.makeMove(player, pos);
        gameRepository.save(game);

        log.info("✅ Human move saved: game={}, position=({},{})", id, pos.row(), pos.col());

        // Als het spel nog bezig is en de volgende speler een AI is, laat AI een zet maken
        if (!game.getStatus().isFinished() && game.isAiMode()) {
            game = makeAiMove(game);
        }

        return game;
    }

    private Game makeAiMove(Game game) {
        try {
            log.info("🤖 Requesting AI move for game: {}", game.getId().id());

            // Build het SIMPELE contract volgens IAI document
            AiMoveRequest request = buildSimpleAiRequest(game);

            String aiEndpoint = aiServiceUrl + "/api/tictactoe/ai-move";
            AiMoveResponse response = restTemplate.postForObject(
                    aiEndpoint,
                    request,
                    AiMoveResponse.class
            );

            if (response == null) {
                log.error("❌ AI service returned null response");
                return game;
            }

            log.info("✅ AI chose move: row={}, col={}", response.row(), response.col());

            // Bepaal welke speler de AI is
            PlayerId aiPlayerId = game.getNextToMove() == PlayerSymbol.O
                    ? game.getPlayerO()
                    : game.getPlayerX();

            game.makeMove(aiPlayerId, new Position(response.row(), response.col()));
            gameRepository.save(game);

            log.info("✅ AI move applied and saved");

        } catch (Exception e) {
            log.error("❌ Failed to get AI move: {}", e.getMessage(), e);
        }

        return game;
    }

    /**
     * Bouwt het SIMPELE AI request volgens IAI contract voor Tic Tac Toe:
     * - boardState: 1 = human, 0 = empty, -1 = AI
     * - currentPlayer: "1" = human, "-1" = AI
     */
    private AiMoveRequest buildSimpleAiRequest(Game game) {
        int[][] boardState = new int[3][3];

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                PlayerSymbol symbol = game.getBoard().getSymbolAt(new Position(r, c));
                if (symbol == null) {
                    boardState[r][c] = 0;  // Empty
                } else {
                    // X = human (1), O = AI (-1)
                    // Of andersom afhankelijk van setup
                    boardState[r][c] = (symbol == PlayerSymbol.X) ? 1 : -1;
                }
            }
        }

        // currentPlayer: "1" voor X, "-1" voor O
        String currentPlayer = (game.getNextToMove() == PlayerSymbol.X) ? "1" : "-1";

        return new AiMoveRequest(boardState, currentPlayer);
    }

    public void closeGame(UUID id) {
        Game game = gameRepository.findById(new GameId(id));
        if (game == null) return;

        game.close();
        gameRepository.save(game);
    }
}