package be.kdg.ipj3.tic_tac_toe.infrastructure.game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;


public interface JpaGameRepository extends JpaRepository<JpaGameEntity, UUID> {
    @Query("SELECT g FROM JpaGameEntity g WHERE g.sessionId = :sessionId AND g.playerXId = :playerId AND g.status = 'IN_PROGRESS' ")
    Optional<JpaGameEntity> findBySessionIdAndPlayerId(UUID sessionId, UUID playerId);


    @Query("SELECT g FROM JpaGameEntity g WHERE g.sessionId = :sessionId AND g.status = 'IN_PROGRESS' ")
    Optional<JpaGameEntity>  findBySessionId(UUID sessionId);
}
