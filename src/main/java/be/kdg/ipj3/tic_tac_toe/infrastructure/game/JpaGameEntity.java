package be.kdg.ipj3.tic_tac_toe.infrastructure.game;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;


@Entity
@Table(name = "games")
@Getter
@NoArgsConstructor
public class JpaGameEntity {

    @Id
    private UUID id;

    @Column(name = "player_x_id", nullable = false)
    private UUID playerXId;

    @Column(name = "player_o_id", nullable = false)
    private UUID playerOId;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "board_state", length = 500)
    private String boardState;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private GameStatusEnum status;


    @Column(name = "is_ai_mode", nullable = false)
    private boolean isAiMode;

    @Enumerated(EnumType.STRING)
    @Column(name = "next_to_move", nullable = false)
    private PlayerSymbolEnum nextToMove;

    @Column(nullable = false)
    private String playerXType;

    @Column(nullable = false)
    private String playerOType;

    @Column(nullable = false)
    private int movesCount;

    public JpaGameEntity(UUID id, UUID playerXId, UUID playerOId, UUID sessionId,
                         String boardState, GameStatusEnum status, PlayerSymbolEnum nextToMove, boolean isAiMode, String playerXType, String playerOType, int movesCount) {
        this.id = id;
        this.playerXId = playerXId;
        this.playerOId = playerOId;
        this.sessionId = sessionId;
        this.boardState = boardState;
        this.status = status;
        this.nextToMove = nextToMove;
        this.isAiMode = isAiMode;
        this.playerXType = playerXType;
        this.playerOType = playerOType;
        this.movesCount = movesCount;
    }

    public void updateState(String boardState, GameStatusEnum status, PlayerSymbolEnum nextToMove,int movesCount) {
        this.boardState = boardState;
        this.status = status;
        this.nextToMove = nextToMove;
        this.movesCount = movesCount;
    }
}