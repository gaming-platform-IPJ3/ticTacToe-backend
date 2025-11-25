package be.kdg.ipj3.tic_tac_toe.domain.player;

public enum PlayerSymbol {
    X,
    O;


    public PlayerSymbol opponent() {
        return this == X ? O : X;
    }
}
