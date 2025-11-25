package be.kdg.ipj3.tic_tac_toe.domain.game;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record GameId(UUID id) {
    public GameId {
        Assert.notNull(id, "ID cannot be null");
    }

    public static GameId create() {
        return new GameId(UUID.randomUUID());
    }


}