package be.kdg.ipj3.tic_tac_toe.domain.events;

import org.jmolecules.ddd.annotation.ValueObject;

//todo: bespreken welke data moet ook meegegeven
@ValueObject
public record GameStartEvent(
        long playerId,
        long gameId
) {
}
