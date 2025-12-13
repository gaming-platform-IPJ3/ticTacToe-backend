package be.kdg.ipj3.tic_tac_toe.domain.game;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record SessionId (UUID id) {
    public SessionId {
        Assert.notNull(id, "uuid must not be null");
    }
}
