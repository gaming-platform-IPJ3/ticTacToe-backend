package be.kdg.ipj3.tic_tac_toe.application;

import be.kdg.ipj3.tic_tac_toe.api.*;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.events.AchievementUnlockedEvent;
import be.kdg.ipj3.tic_tac_toe.domain.game.*;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerType;
import be.kdg.ipj3.tic_tac_toe.infrastructure.PlatformClient;
import be.kdg.ipj3.tic_tac_toe.infrastructure.messaging.AchievementPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class GameService {

    private final GameRepository gameRepository;
    private final AiService aiService;
    private final AchievementPublisher achievementPublisher;
    private final PlatformClient platform;

    @Value("${game.name}")
    private String gameName;

    public GameService(GameRepository gameRepository, AiService aiService, AchievementPublisher achievementPublisher, PlatformClient platform) {
        this.gameRepository = gameRepository;
        this.aiService = aiService;
        this.achievementPublisher = achievementPublisher;
        this.platform = platform;
    }

    public Game createGame(Player playerX, Player playerO, SessionId sessionId) {
        closeExistingActiveGames(sessionId, playerX.getId());

        Game game = new Game(playerX, playerO, sessionId);
        gameRepository.save(game);

        log.info("✅ Game created: id={}, playerX={}, playerO={}, aiMode={}",
                game.getId().id(), playerX.getId().id(), playerO.getId().id(), playerO.getType() == PlayerType.AI);

        return game;
    }


    public Game createGameOnline(Player playerX, Player playerO, SessionId sessionId) {
        Game existingGame = gameRepository.findBySessionId(sessionId);

        if (existingGame != null) {
            log.info("🔄 Game already exists for session {}, returning existing game", sessionId.id());
            return existingGame;
        }

        closeExistingActiveGames(sessionId, playerX.getId());

        Game game = new Game(playerX, playerO, sessionId);
        gameRepository.save(game);

        log.info("✅ Online game created: id={}, playerX={}, playerO={}",
                game.getId().id(), playerX.getId().id(), playerO.getId().id());

        return game;
    }

    public Game getGame(UUID id) {
        Game game = gameRepository.findById(new GameId(id));
        if (game == null) {
            throw new IllegalArgumentException("Game not found: " + id);
        }
        return game;
    }

    public Game getGameBySessionId(UUID sessionId) {
        Game game = gameRepository.findBySessionId(new SessionId(sessionId));
        if (game == null) {
            throw new IllegalArgumentException("Game not found for session: " + sessionId);
        }
        return game;
    }

    public Game makeMove(UUID gameId, PlayerId playerId, Position position) {
        Game game = getGame(gameId);

        game.makeMove(playerId, position);
        gameRepository.save(game);
        handleDomainEvents(game);

        log.info("✅ Human move saved: game={}, position=({},{})", gameId, position.row(), position.col());

        if (!game.getStatus().isFinished() && game.isAiMode()) {
            game = makeAiMove(game);
        }

        return game;
    }

    public void closeGame(UUID id) {
        Game game = gameRepository.findById(new GameId(id));
        if (game == null) {
            log.warn("Cannot close game - game not found: {}", id);
            return;
        }
        platform.closeSession(game.getSessionId().id());
        game.close();
        gameRepository.save(game);
        log.info("🔒 Game closed: {}", id);
    }

    private void closeExistingActiveGames(SessionId sessionId, PlayerId playerId) {
        Optional<Game> existingGame = gameRepository.findBySessionIdAndPlayerId(
                sessionId.id(),
                playerId.id()
        );

        existingGame.ifPresent(game -> {
            if (!game.getStatus().isFinished()) {
                log.info("🔄 Closing existing active game for session {}", sessionId.id());
                game.close();
                gameRepository.save(game);
            }
        });
    }

    private Game makeAiMove(Game game) {
        try {
            log.info("🤖 Requesting AI move for game: {}", game.getId().id());
            AiRequest request = buildAiRequest(game);
            AiMoveResponse move = aiService.requestAiMove(request);

            log.info("✅ AI chose move: bestmove={}, row={}, col={}", move.best_move(), move.row(), move.col());

            PlayerId aiPlayerId = game.getNextToMove() == PlayerSymbol.O
                    ? game.getPlayerO()
                    : game.getPlayerX();

            game.makeMove(aiPlayerId, new Position(move.row(), move.col()));
            gameRepository.save(game);

            log.info("✅ AI move applied and saved");

        } catch (Exception e) {
            log.error("❌ Failed to get AI move: {}", e.getMessage(), e);
        }

        return game;
    }

    private AiRequest buildAiRequest(Game game) {
        int[][] boardState = buildBoardState(game);
        ArrayList<LegalAction> legalActions = calculateLegalActions(boardState);
        GameStatusDto gameStatus = buildGameStatus(game);
        int turnNumber = calculateTurnNumber(boardState, game);
        CurrentPlayer currentPlayer = buildCurrentPlayer(game);

        return new AiRequest(
                new BoardDimensions(3, 3),
                boardState,
                currentPlayer,
                turnNumber,
                legalActions,
                gameStatus
        );
    }

    private int[][] buildBoardState(Game game) {
        int[][] boardState = new int[3][3];

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                PlayerSymbol symbol = game.getBoard().getSymbolAt(new Position(row, col));
                if (symbol == null) {
                    boardState[row][col] = 0;
                } else {
                    boardState[row][col] = (symbol == PlayerSymbol.X) ? 1 : -1;
                }
            }
        }

        return boardState;
    }

    private ArrayList<LegalAction> calculateLegalActions(int[][] boardState) {
        ArrayList<LegalAction> legalActions = new ArrayList<>();

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (boardState[row][col] == 0) {
                    legalActions.add(new LegalAction(row, col));
                }
            }
        }

        return legalActions;
    }

    private GameStatusDto buildGameStatus(Game game) {
        String outcome = switch (game.getStatus()) {
            case X_WON -> "X_WON";
            case O_WON -> "O_WON";
            case DRAW -> "DRAW";
            case IN_PROGRESS -> null;
            default -> null;
        };

        return new GameStatusDto(game.getStatus() == GameStatus.IN_PROGRESS, outcome);
    }

    private int calculateTurnNumber(int[][] boardState, Game game) {
        int filledCells = 0;
        for (int[] row : boardState) {
            for (int cell : row) {
                if (cell != 0) {
                    filledCells++;
                }
            }
        }
        return filledCells + (game.getStatus().isFinished() ? 0 : 1);
    }

    private CurrentPlayer buildCurrentPlayer(Game game) {
        PlayerSymbol nextSymbol = game.getNextToMove();
        PlayerId nextPlayerId = nextSymbol == PlayerSymbol.X
                ? game.getPlayerX()
                : game.getPlayerO();

        return new CurrentPlayer(
                nextPlayerId.id(),
                nextSymbol == PlayerSymbol.X ? "X" : "O"
        );
    }

    private void handleDomainEvents(Game game) {
        for (Object event : game.getDomainEvents()) {
            if (event instanceof AchievementUnlockedEvent domainEvent) {
                AchievementUnlockedMessage message = new AchievementUnlockedMessage(
                        gameName,
                        domainEvent.sessionId(),
                        domainEvent.winner(),
                        domainEvent.achievement().name(),
                        domainEvent.unlockedAt()
                );

                achievementPublisher.publish(message);
                log.info("📢 Published achievement message: {}", message);
            }
        }
        game.clearDomainEvents();
    }
}
