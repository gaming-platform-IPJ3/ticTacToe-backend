package be.kdg.ipj3.tic_tac_toe.application;

import be.kdg.ipj3.tic_tac_toe.api.*;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.events.AchievementUnlockedEvent;
import be.kdg.ipj3.tic_tac_toe.domain.game.*;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerType;
import be.kdg.ipj3.tic_tac_toe.infrastructure.messaging.AchievementPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.UUID;

@Slf4j
@Service
public class GameService {

    private final GameRepository gameRepository;
    private final AiService aiService;
    private final AchievementPublisher achievementPublisher;
    @Value("${game.name}")
    private String gameName;

    public GameService(GameRepository gameRepository, AiService aiService, AchievementPublisher achievementPublisher) {
        this.gameRepository = gameRepository;
        this.aiService = aiService;
        this.achievementPublisher = achievementPublisher;
    }

    public Game createGame(Player x, Player o, SessionId sessionId) {
        var existingGames = gameRepository.findBySessionIdAndPlayerId(
                sessionId.id(),
                x.getId().id()
        );

        existingGames.ifPresent(existingGame -> {
            if (!existingGame.getStatus().isFinished()) {
                log.info("🔄 Closing existing active game for session {}", sessionId.id());
                existingGame.close();
                gameRepository.save(existingGame);
            }
        });

        Game game = new Game(x, o, sessionId);
        gameRepository.save(game);

        log.info("✅ Game created: id={}, playerX={}, playerO={}, aiMode={}",
                game.getId().id(), x.getId().id(), o.getId().id(), o.getType() == PlayerType.AI);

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
        handleDomainEvents(game);
        log.info("✅ Human move saved: game={}, position=({},{})", id, pos.row(), pos.col());

        if (!game.getStatus().isFinished() && game.isAiMode()) {
            game = makeAiMove(game);
        }

        return game;
    }

    private Game makeAiMove(Game game) {
        try {
            log.info("🤖 Requesting AI move for game: {}", game.getId().id());
            AiRequest request = buildAiRequest(game);
            AiMoveResponse move = aiService.requestAiMove(request);


            log.info("✅ AI chose move: bestmove= {}, row={}, col={}", move.best_move(), move.row(), move.col());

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
        int[][] boardState = new int[3][3];

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                PlayerSymbol symbol = game.getBoard().getSymbolAt(new Position(r, c));
                if (symbol == null) {
                    boardState[r][c] = 0;
                } else {

                    boardState[r][c] = (symbol == PlayerSymbol.X) ? 1 : -1;
                }
            }
        }

        var legalActions = new ArrayList<LegalAction>();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (boardState[r][c] == 0) {
                    legalActions.add(new LegalAction(r, c));
                }
            }
        }

        String outcome = null;
        switch (game.getStatus()) {
            case X_WON -> outcome = "X_WON";
            case O_WON -> outcome = "O_WON";
            case DRAW -> outcome = "DRAW";
            case IN_PROGRESS -> outcome = null;
        }
        GameStatusDto gameStatus = new GameStatusDto(game.getStatus() == GameStatus.IN_PROGRESS, outcome);


        int filled = 0;
        for (int[] row : boardState) {
            for (int cell : row) {
                if (cell != 0) filled++;
            }
        }
        int turnNumber = filled + (game.getStatus().isFinished() ? 0 : 1);


        PlayerSymbol next = game.getNextToMove();
        CurrentPlayer currentPlayer = new CurrentPlayer(
                (next == PlayerSymbol.X ? game.getPlayerX() : game.getPlayerO()).id(),
                next == PlayerSymbol.X ? "X" : "O"
        );

        return new AiRequest(
                new BoardDimensions(3, 3),
                boardState,
                currentPlayer,
                turnNumber,
                legalActions,
                gameStatus
        );
    }

    public void closeGame(UUID id) {
        Game game = gameRepository.findById(new GameId(id));
        if (game == null) return;

        game.close();
        gameRepository.save(game);
    }

    private void handleDomainEvents(Game game) {
        for (Object event : game.getDomainEvents()) {

            if (event instanceof AchievementUnlockedEvent domainEvent) {

                var message = new AchievementUnlockedMessage(
                        gameName,
                        domainEvent.sessionId(),
                        domainEvent.winner(),
                        domainEvent.achievement().name(),
                        domainEvent.unlockedAt()
                );

                achievementPublisher.publish(message);
                log.info("Published achievement message: {}", message);
            }
        }
        game.clearDomainEvents();
    }

    // Add this method to GameService.java

    public Game createGameOnline(Player x, Player o, SessionId sessionId) {
        // Check for existing active games for this session
        var existingGames = gameRepository.findBySessionIdAndPlayerId(
                sessionId.id(),
                x.getId().id()
        );

        existingGames.ifPresent(existingGame -> {
            if (!existingGame.getStatus().isFinished()) {
                log.info("🔄 Closing existing active game for session {}", sessionId.id());
                existingGame.close();
                gameRepository.save(existingGame);
            }
        });

        // Create online game (both players are HUMAN)
        Game game = new Game(x, o, sessionId);
        gameRepository.save(game);

        log.info("✅ Online game created: id={}, playerX={}, playerO={}",
                game.getId().id(), x.getId().id(), o.getId().id());

        return game;
    }

    public Game getGameBySessionId(UUID sessionId) {
        Game game = gameRepository.findBySessionId(new SessionId(sessionId));
        if (game == null) {
            throw new IllegalArgumentException("Game not found for session: " + sessionId);
        }
        return game;
    }
}

