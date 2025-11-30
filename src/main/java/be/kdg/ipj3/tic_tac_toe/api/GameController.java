package be.kdg.ipj3.tic_tac_toe.api;

import be.kdg.ipj3.tic_tac_toe.application.GameService;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.game.Game;
import be.kdg.ipj3.tic_tac_toe.domain.game.SessionId;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
public class GameController {
    private GameService gameService;
    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping("/game/{id}")
    public GameDto getGame(@PathVariable UUID id) {
        return GameDto.from(gameService.getGame(id));
    }


    @PostMapping("/create-game-vs-ai")
    public Map<String, String> createGameVsAi(@RequestBody CreateGameDtoVsAi request) {
        Player x = new Player(
                new PlayerId(request.playerId()),
                request.playerName(),
                PlayerType.HUMAN
        );

        Player o = new Player(new PlayerId(UUID.randomUUID()), "tom", PlayerType.AI);
        SessionId sessionId = new SessionId(request.sessionId());

        Game game = gameService.createGame(x, o, sessionId);
        return Map.of(
                "gameId", game.getId().id().toString(),
                "playerXId", x.getId().id().toString(),
                "playerOId", o.getId().id().toString(),
                "sessionId", request.sessionId().toString()
        );
    }

    @PostMapping("/game/{id}/move")
    public GameDto makeMove(@PathVariable UUID id, @RequestBody MoveRequest request) {
        Game game = gameService.makeMove(id, new PlayerId(request.playerId()), new Position(request.row(), request.col()));
        return GameDto.from(game);
    }
    // Optional: endpoint to forward arbitrary AI requests if needed
    // Disabled since AI is triggered automatically after each move.
}


