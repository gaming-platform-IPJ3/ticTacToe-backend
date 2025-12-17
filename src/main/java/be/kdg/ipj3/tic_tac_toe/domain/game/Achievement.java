package be.kdg.ipj3.tic_tac_toe.domain.game;

import lombok.Getter;

@Getter
public enum Achievement {
    BLIKSEMSNEL("Win een spel in 3 zetten", 50),
    RIJ_VAN_DE_DAG("Win een spel met een diagonale rij", 30),
    LAATSTE_SECONDE("Win een spel met de laatste zet", 20);

    private final String description;
    private final int points;

    Achievement(String description, int points) {
        this.description = description;
        this.points = points;
    }

}