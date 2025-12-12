package be.kdg.ipj3.tic_tac_toe.domain.game;

public enum Achievement {
    BLIKSEMSNEL("Win een spel in 3 zetten"),
    RIJ_VAN_DE_DAG("Win een spel met een diagonale rij"),
    LAATSTE_SECONDE("Win een spel met de laatste zet");

    private final String description;

    Achievement(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
