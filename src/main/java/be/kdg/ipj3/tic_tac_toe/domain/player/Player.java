package be.kdg.ipj3.tic_tac_toe.domain.player;

import org.jmolecules.ddd.annotation.Entity;

@Entity
public class Player {
    private final PlayerId id;
    private  String name;
    private  PlayerType type;

    public Player(PlayerId id, String name, PlayerType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    //tijdelijk
    public Player(PlayerId id) {
        this.id = id;
    }

    public PlayerId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public PlayerType getType() {
        return type;
    }
}

