package be.kdg.ipj3.tic_tac_toe.domain.game;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record SessionId (UUID uuid) {
    public SessionId {
        Assert.notNull(uuid, "uuid must not be null");
    }
}
