package be.kdg.ipj3.tic_tac_toe.domain.player;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record PlayerId(UUID id) {
    public PlayerId{
        Assert.notNull(id,"ID cannot be null");
    }
}
