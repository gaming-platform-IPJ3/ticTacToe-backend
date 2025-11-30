package be.kdg.ipj3.tic_tac_toe.domain.game;

import be.kdg.ipj3.tic_tac_toe.domain.board.Board;
import be.kdg.ipj3.tic_tac_toe.domain.board.IllegalMoveException;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.util.UUID;

@AggregateRoot
public class Game {
    private GameId id;
    private final PlayerId playerX;
    private final PlayerId playerO;
    private Board board;
    private GameStatus status;
    private PlayerSymbol nextToMove;
    private SessionId sessionId;

    public Game(Player playerX, Player playerO, SessionId sessionId) {
        this.id = new GameId(UUID.randomUUID());
        this.playerX = playerX.getId();
        this.playerO = playerO.getId();
        this.board = Board.empty();
        this.status = GameStatus.IN_PROGRESS;
        this.nextToMove = PlayerSymbol.X;
        this.sessionId = sessionId;
    }

    public GameId getId() {
        return id;
    }

    public Board getBoard() {
        return board;
    }

    public GameStatus getStatus() {
        return status;
    }

    public PlayerSymbol getNextToMove() {
        return nextToMove;
    }

    public PlayerId getPlayerXId() {
        return playerX;
    }

    public PlayerId getPlayerOId() {
        return playerO;
    }

    public void makeMove(PlayerId player, Position pos) {
        if (status.isFinished()) {
            throw new IllegalMoveException("Game already finished");
        }

        validateTurn(player);

        board = board.placeSymbol(nextToMove, pos);

        if (board.hasWinner(nextToMove)) {
            status = (nextToMove == PlayerSymbol.X) ? GameStatus.X_WON : GameStatus.O_WON;
            return;
        }

        if (board.isFull()) {
            status = GameStatus.DRAW;
            return;
        }

        nextToMove = nextToMove.opponent();
    }

    private void validateTurn(PlayerId player) {
        if (nextToMove == PlayerSymbol.X && !playerX.equals(player)) {
            throw new IllegalMoveException("It's X's turn");
        }
        if (nextToMove == PlayerSymbol.O && !playerO.equals(player)) {
            throw new IllegalMoveException("It's O's turn");
        }
    }
}
