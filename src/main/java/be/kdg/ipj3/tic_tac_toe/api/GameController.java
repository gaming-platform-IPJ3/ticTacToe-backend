package be.kdg.ipj3.tic_tac_toe.api;

import be.kdg.ipj3.tic_tac_toe.application.GameService;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.game.Game;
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


    //todo handleAI move
    //for testing will be done thru messaging
    @PostMapping("/game")
    public Map<String, String> createGame() {
        Player x = new Player(new PlayerId(UUID.randomUUID()), "tom", PlayerType.HUMAN);
        Player o = new Player(new PlayerId(UUID.randomUUID()), "tom", PlayerType.HUMAN);
        Game game = gameService.createGame(x, o);
        return Map.of(
                "gameId", game.getId().id().toString(),
                "playerXId", x.getId().id().toString(),
                "playerOId", o.getId().id().toString()
        );
    }

    @PostMapping("/game/{id}/move")
    public GameDto makeMove(@PathVariable UUID id, @RequestBody MoveRequest request) {
        Game game = gameService.makeMove(id, new PlayerId(request.playerId()), new Position(request.row(), request.col()));
        return GameDto.from(game);
    }
}


