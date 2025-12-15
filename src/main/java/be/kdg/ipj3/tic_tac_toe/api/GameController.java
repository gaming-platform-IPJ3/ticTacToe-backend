package be.kdg.ipj3.tic_tac_toe.api;

import be.kdg.ipj3.tic_tac_toe.application.GameService;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.game.Game;
import be.kdg.ipj3.tic_tac_toe.domain.game.SessionId;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;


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
        try {
            Game game = gameService.getGameBySessionId(sessionId);
            return ResponseEntity.ok(GameDto.from(game));
        } catch (IllegalArgumentException e) {
            log.warn("No game found for session: {}", sessionId);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/create-game-vs-ai")
    public ResponseEntity<Map<String, String>> createGameVsAi(@RequestBody CreateGameDtoVsAi request) {
        UUID sessionId = request.getSessionIdAsUuid();
        Player x = new Player(new PlayerId(request.getPlayerIdAsUuid()), request.playerName(), PlayerType.HUMAN);
        Player o = new Player(new PlayerId(UUID.randomUUID()), "AI", PlayerType.AI);

        Game game = gameService.createGame(x, o, new SessionId(sessionId));

        return ResponseEntity.ok(Map.of("gameId", game.getId().id().toString()));
    }

    @PostMapping("/create-game-local")
    public ResponseEntity<Map<String, String>> createGameLocal(@RequestBody CreateLocalGameRequest request) {

        try {
            UUID playerIdUuid = request.getPlayerIdAsUuid();
            UUID sessionIdUuid = request.getSessionIdAsUuid();

            Player x = new Player(
                    new PlayerId(playerIdUuid),
                    request.playerName(),
                    PlayerType.HUMAN
            );

            Player o = new Player(
                    new PlayerId(playerIdUuid),
                    request.playerName(),
                    PlayerType.HUMAN
            );

            Game game = gameService.createGame(x, o, new SessionId(sessionIdUuid));

            log.info("✅ Local game created successfully: {}", game.getId().id());

            return ResponseEntity.ok(Map.of(
                    "gameId", game.getId().id().toString(),
                    "playerXId", x.getId().id().toString(),
                    "playerOId", o.getId().id().toString(),
                    "sessionId", sessionIdUuid.toString()
            ));
        } catch (IllegalArgumentException e) {
            log.error("❌ Invalid UUID format: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("❌ Failed to create local game", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/create-game-online")
    public ResponseEntity<Map<String, String>> createGameOnline(@RequestBody CreateOnlineGameRequest request) {

        try {
            UUID sessionIdUuid = request.getSessionIdAsUuid();
            UUID playerXId = request.getPlayerXIdAsUuid();
            UUID playerOId = request.getPlayerOIdAsUuid();

            log.info("🌐 Creating online game for session: {}", sessionIdUuid);
            log.info("👥 Players - X: {}, O: {}", playerXId, playerOId);

            Player x = new Player(
                    new PlayerId(playerXId),
                    "Player X",
                    PlayerType.HUMAN
            );

            Player o = new Player(
                    new PlayerId(playerOId),
                    "Player O",
                    PlayerType.HUMAN
            );

            Game game = gameService.createGameOnline(x, o, new SessionId(sessionIdUuid));

            log.info("✅ Online game created successfully: {}", game.getId().id());

            return ResponseEntity.ok(Map.of(
                    "gameId", game.getId().id().toString(),
                    "playerXId", x.getId().id().toString(),
                    "playerOId", o.getId().id().toString(),
                    "sessionId", sessionIdUuid.toString()
            ));
        } catch (IllegalArgumentException e) {
            log.error("❌ Invalid UUID format: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("❌ Failed to create online game", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/game/{id}/move")
    public ResponseEntity<GameDto> makeMove(@PathVariable UUID id, @RequestBody MoveRequest request) {
        log.debug("🎯 Move request for game {}: player={}, pos=({},{})",
                id, request.playerId(), request.row(), request.col());

        try {
            Game game = gameService.makeMove(
                    id,
                    new PlayerId(request.playerId()),
                    new Position(request.row(), request.col())
            );
            return ResponseEntity.ok(GameDto.from(game));
        } catch (IllegalArgumentException e) {
            log.error("❌ Invalid move: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("❌ Failed to make move", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/game/{id}/close")
    public void closeGame(@PathVariable String id) {
        gameService.closeGame(UUID.fromString(id));
    }

}