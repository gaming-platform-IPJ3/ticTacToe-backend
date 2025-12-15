package be.kdg.ipj3.tic_tac_toe.infrastructure;

import be.kdg.ipj3.tic_tac_toe.domain.game.Game;
import be.kdg.ipj3.tic_tac_toe.domain.game.GameId;
import be.kdg.ipj3.tic_tac_toe.domain.game.GameRepository;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerType;
import be.kdg.ipj3.tic_tac_toe.infrastructure.game.GameStatusEnum;
import be.kdg.ipj3.tic_tac_toe.infrastructure.game.JpaGameEntity;
import be.kdg.ipj3.tic_tac_toe.infrastructure.game.JpaGameRepository;

import be.kdg.ipj3.tic_tac_toe.domain.board.Board;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.game.*;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;
import be.kdg.ipj3.tic_tac_toe.infrastructure.game.PlayerSymbolEnum;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;


@Repository
public class DbGameRepository implements GameRepository {
    private final JpaGameRepository jpaRepository;

    public DbGameRepository(JpaGameRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }


    @Override
    public void save(Game game) {
        // Convert Board to string: "1,0,-1,0,1,0,0,-1,0"
        String boardState = encodeBoardState(game.getBoard());

        JpaGameEntity entity = jpaRepository.findById(game.getId().id())
                .orElse(null);

        if (entity == null) {
            // New game
            entity = new JpaGameEntity(
                    game.getId().id(),
                    game.getPlayerX().id(),
                    game.getPlayerO().id(),
                    game.getSessionId().id(),
                    boardState,
                    mapStatus(game.getStatus()),
                    mapSymbol(game.getNextToMove()),
                    game.isAiMode(),
                    game.getPlayerXType().name(),
                    game.getPlayerOType().name(),
                    game.getMovesCount()
            );
        } else {
            // Update existing
            entity.updateState(
                    boardState,
                    mapStatus(game.getStatus()),
                    mapSymbol(game.getNextToMove()),
                    game.getMovesCount()
            );
        }

        jpaRepository.save(entity);
    }

    @Override
    public Game findById(GameId id) {
        return jpaRepository.findById(id.id())
                .map(this::toDomain)
                .orElse(null);
    }

    @Override
    public Optional<Game> findBySessionIdAndPlayerId(UUID sessionId, UUID playerId) {

        return jpaRepository.findBySessionIdAndPlayerId(sessionId, playerId)
                .map(this::toDomain);
    }

    @Override
    public Game findBySessionId(SessionId sessionId) {
        return jpaRepository.findBySessionId(sessionId.id())
                .map(this::toDomain)
                .orElse(null);
    }


    // Helper: Encode board to string
    private String encodeBoardState(Board board) {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                PlayerSymbol symbol = board.getSymbolAt(new Position(r, c));
                if (symbol == PlayerSymbol.X) sb.append("1");
                else if (symbol == PlayerSymbol.O) sb.append("-1");
                else sb.append("0");

                if (r < 2 || c < 2) sb.append(",");
            }
        }
        return sb.toString();
    }

    // Helper: Decode board from string
    private Board decodeBoardState(String boardState) {
        String[] values = boardState.split(",");
        int index = 0;

        // Create mutable array for building board
        PlayerSymbol[][] cells = new PlayerSymbol[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int val = Integer.parseInt(values[index++]);
                cells[r][c] = val == 1 ? PlayerSymbol.X : val == -1 ? PlayerSymbol.O : null;
            }
        }

        // Reconstruct board by applying moves
        Board board = Board.empty();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (cells[r][c] != null) {
                    board = board.placeSymbol(cells[r][c], new Position(r, c));
                }
            }
        }
        return board;
    }

    // Helper: Convert domain to entity enums
    private GameStatusEnum mapStatus(GameStatus status) {
        return switch (status) {
            case IN_PROGRESS -> GameStatusEnum.IN_PROGRESS;
            case X_WON -> GameStatusEnum.X_WON;
            case O_WON -> GameStatusEnum.O_WON;
            case DRAW -> GameStatusEnum.DRAW;
            case CANCELLED -> GameStatusEnum.CANCELLED;
        };
    }

    private PlayerSymbolEnum mapSymbol(PlayerSymbol symbol) {
        return symbol == PlayerSymbol.X ? PlayerSymbolEnum.X : PlayerSymbolEnum.O;
    }

    // Helper: Convert entity to domain
    private GameStatus mapStatus(GameStatusEnum status) {
        return switch (status) {
            case IN_PROGRESS -> GameStatus.IN_PROGRESS;
            case X_WON -> GameStatus.X_WON;
            case O_WON -> GameStatus.O_WON;
            case DRAW -> GameStatus.DRAW;
            case CANCELLED -> GameStatus.CANCELLED;
        };
    }

    private PlayerSymbol mapSymbol(PlayerSymbolEnum symbol) {
        return symbol == PlayerSymbolEnum.X ? PlayerSymbol.X : PlayerSymbol.O;
    }

    private Game toDomain(JpaGameEntity entity) {
        Board board = decodeBoardState(entity.getBoardState());
        GameStatus status = mapStatus(entity.getStatus());
        PlayerSymbol nextToMove = mapSymbol(entity.getNextToMove());
        SessionId sessionId = new SessionId(entity.getSessionId());
        boolean isAiMode = entity.isAiMode();

        return new Game(
                new GameId(entity.getId()),
                new PlayerId(entity.getPlayerXId()),
                new PlayerId(entity.getPlayerOId()),
                sessionId,
                board,
                status,
                nextToMove,
                isAiMode,
                PlayerType.valueOf(entity.getPlayerXType()),
                PlayerType.valueOf(entity.getPlayerOType()),
                entity.getMovesCount()

        );
    }


}
