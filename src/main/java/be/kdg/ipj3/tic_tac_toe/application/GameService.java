package be.kdg.ipj3.tic_tac_toe.application;

import be.kdg.ipj3.tic_tac_toe.domain.game.Game;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


@Service
public class GameService {
    private final Map<UUID, Game> games = new HashMap<>();

    public GameService() {}

    public Game createGame(Player x, Player o) {
        Game game = new Game(x, o);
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
        return game;
    }
}
