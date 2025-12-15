package be.kdg.ipj3.tic_tac_toe.domain.game;

import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GameRepository {
    void save(Game game);
    Game findById(GameId id);
    Optional<Game> findBySessionIdAndPlayerId(UUID sessionId, UUID playerId);

    Game findBySessionId(SessionId sessionId);
}
