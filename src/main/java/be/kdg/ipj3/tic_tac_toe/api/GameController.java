package be.kdg.ipj3.tic_tac_toe.api;

import be.kdg.ipj3.tic_tac_toe.application.GameService;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.game.Game;
import be.kdg.ipj3.tic_tac_toe.domain.game.SessionId;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@Slf4j
@RequestMapping("/api")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping("/game/{id}")
    public ResponseEntity<GameDto> getGame(@PathVariable UUID id) {
        Game game = gameService.getGame(id);
        return ResponseEntity.ok(GameDto.from(game));
    }

    @GetMapping("/game/by-session/{sessionId}")
    public ResponseEntity<GameDto> getGameBySession(@PathVariable UUID sessionId) {
        Game game = gameService.getGameBySessionId(sessionId);
        return ResponseEntity.ok(GameDto.from(game));
    }

    @PostMapping("/create-game-vs-ai")
    public ResponseEntity<Map<String, String>> createGameVsAi(@RequestBody CreateGameDtoVsAi request) {
        UUID sessionId = request.getSessionIdAsUuid();

        Player playerX = new Player(
                new PlayerId(request.getPlayerIdAsUuid()),
                request.playerName(),
                PlayerType.HUMAN
        );
        Player playerO = new Player(
                new PlayerId(UUID.randomUUID()),
                "AI",
                PlayerType.AI
        );

        Game game = gameService.createGame(playerX, playerO, new SessionId(sessionId));

        return ResponseEntity.ok(Map.of("gameId", game.getId().id().toString()));
    }

    @PostMapping("/create-game-local")
    public ResponseEntity<Map<String, String>> createGameLocal(@RequestBody CreateLocalGameRequest request) {
        UUID playerIdUuid = request.getPlayerIdAsUuid();
        UUID sessionIdUuid = request.getSessionIdAsUuid();

        Player playerX = new Player(
                new PlayerId(playerIdUuid),
                request.playerName(),
                PlayerType.HUMAN
        );

        Player playerO = new Player(
                new PlayerId(playerIdUuid),
                request.playerName(),
                PlayerType.HUMAN
        );

        Game game = gameService.createGame(playerX, playerO, new SessionId(sessionIdUuid));

        log.info("✅ Local game created successfully: {}", game.getId().id());

        return ResponseEntity.ok(Map.of(
                "gameId", game.getId().id().toString(),
                "playerXId", playerX.getId().id().toString(),
                "playerOId", playerO.getId().id().toString(),
                "sessionId", sessionIdUuid.toString()
        ));
    }

    @PostMapping("/create-game-online")
    public ResponseEntity<Map<String, String>> createGameOnline(@RequestBody CreateOnlineGameRequest request) {
        UUID sessionIdUuid = request.sessionId();
        UUID playerXId = request.playerXId();
        UUID playerOId = request.playerOId();

        log.info("🌐 Creating online game for session: {}", sessionIdUuid);
        log.info("👥 Players - X: {}, O: {}", playerXId, playerOId);

        Player playerX = new Player(
                new PlayerId(playerXId),
                "Player X",
                PlayerType.HUMAN
        );

        Player playerO = new Player(
                new PlayerId(playerOId),
                "Player O",
                PlayerType.HUMAN
        );

        Game game = gameService.createGameOnline(playerX, playerO, new SessionId(sessionIdUuid));

        log.info("✅ Online game created successfully: {}", game.getId().id());

        return ResponseEntity.ok(Map.of(
                "gameId", game.getId().id().toString(),
                "playerXId", playerX.getId().id().toString(),
                "playerOId", playerO.getId().id().toString(),
                "sessionId", sessionIdUuid.toString()
        ));
    }

    @PostMapping("/game/{id}/move")
    public ResponseEntity<GameDto> makeMove(@PathVariable UUID id, @RequestBody MoveRequest request) {
        log.debug("🎯 Move request for game {}: player={}, pos=({},{})",
                id, request.playerId(), request.row(), request.col());

        Game game = gameService.makeMove(
                id,
                new PlayerId(request.playerId()),
                new Position(request.row(), request.col())
        );

        return ResponseEntity.ok(GameDto.from(game));
    }

    @PostMapping("/game/{id}/close")
    public ResponseEntity<Void> closeGame(@PathVariable UUID id) {
        gameService.closeGame(id);
        return ResponseEntity.noContent().build();
    }


    @PostMapping("/game/{id}/vote/play-again")
    public ResponseEntity<VotingStatusDto> votePlayAgain(
            @PathVariable UUID id,
            @RequestBody VoteRequest request
    ) {
        log.info("✅ Vote PLAY_AGAIN received: game={}, player={}", id, request.playerId());
        gameService.votePlayAgain(id, request.playerId());

        GameService.GameVotingInfo info = gameService.getVotingInfo(id);
        return ResponseEntity.ok(new VotingStatusDto(
                info.playAgainCount(),
                info.anyPlayerLeft(),
                info.newGameId() != null ? info.newGameId().toString() : null
        ));
    }

    @PostMapping("/game/{id}/vote/leave")
    public ResponseEntity<Void> voteLeave(
            @PathVariable UUID id,
            @RequestBody VoteRequest request
    ) {
        log.info("❌ Vote LEAVE received: game={}, player={}", id, request.playerId());
        gameService.voteLeave(id, request.playerId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/game/{id}/voting-status")
    public ResponseEntity<VotingStatusDto> getVotingStatus(@PathVariable UUID id) {
        GameService.GameVotingInfo info = gameService.getVotingInfo(id);
        return ResponseEntity.ok(new VotingStatusDto(
                info.playAgainCount(),
                info.anyPlayerLeft(),
                info.newGameId() != null ? info.newGameId().toString() : null
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.error("❌ Invalid request: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        log.error("❌ Unexpected error", ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("An unexpected error occurred"));
    }

    record ErrorResponse(String message) {}
    record VoteRequest(UUID playerId) {}
    record VotingStatusDto(int playAgainCount, boolean anyPlayerLeft, String newGameId) {}
}