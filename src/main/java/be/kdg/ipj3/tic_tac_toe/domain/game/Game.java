package be.kdg.ipj3.tic_tac_toe.domain.game;

import be.kdg.ipj3.tic_tac_toe.domain.board.Board;
import be.kdg.ipj3.tic_tac_toe.domain.board.IllegalMoveException;
import be.kdg.ipj3.tic_tac_toe.domain.board.Position;
import be.kdg.ipj3.tic_tac_toe.domain.events.AchievementUnlockedEvent;
import be.kdg.ipj3.tic_tac_toe.domain.player.Player;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerId;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerSymbol;
import be.kdg.ipj3.tic_tac_toe.domain.player.PlayerType;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@AggregateRoot
@Getter
@Slf4j
public class Game {
    private GameId id;
    private final PlayerId playerX;
    private PlayerId playerO;
    private final PlayerType playerXType;
    private PlayerType playerOType;
    private Board board;
    private GameStatus status;
    private PlayerSymbol nextToMove;
    private SessionId sessionId;
    private final boolean isAiMode;
    private int movesCount = 0;

    private final List<Object> domainEvents = new ArrayList<>();



    public Game(Player playerX, Player playerO, SessionId sessionId) {
        this.id = new GameId(UUID.randomUUID());
        this.playerX = playerX.getId();
        this.playerO = playerO.getId();
        this.board = Board.empty();
        this.status = GameStatus.IN_PROGRESS;
        this.playerXType = playerX.getType();
        this.playerOType = playerO.getType();
        this.nextToMove = PlayerSymbol.X;
        this.sessionId = sessionId;
        this.isAiMode = playerO.getType() == PlayerType.AI || playerX.getType() == PlayerType.AI;
    }

    public Game(GameId id, PlayerId playerX, PlayerId playerO, SessionId sessionId,
                Board board, GameStatus status, PlayerSymbol nextToMove, boolean isAiMode,
                PlayerType playerXType, PlayerType playerOType, int movesCount) {
        this.id = id;
        this.playerX = playerX;
        this.playerO = playerO;
        this.playerXType = playerXType;
        this.playerOType = playerOType;
        this.sessionId = sessionId;
        this.board = board;
        this.status = status;
        this.nextToMove = nextToMove;
        this.isAiMode = isAiMode;
        this.movesCount = movesCount;
    }

    public boolean isWinnerAI(PlayerSymbol winner) {
        return winner == PlayerSymbol.X
                ? playerXType == PlayerType.AI
                : playerOType == PlayerType.AI;
    }

    public void setPlayerO(PlayerId newPlayerO, PlayerType type) {
        if (this.playerOType != PlayerType.HUMAN || this.isAiMode) {
            throw new IllegalStateException("Cannot change player O in this game mode");
        }

        // Only allow setting player O once at game start
        if (this.movesCount > 0) {
            throw new IllegalStateException("Cannot change player O after game has started");
        }

        this.playerO = newPlayerO;
        this.playerOType = type;
        log.info("✅ Player O set for online game: {}", newPlayerO.id());
    }


    protected void registerEvent(Object event) {
        domainEvents.add(event);
    }

    public List<Object> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    public void makeMove(PlayerId player, Position pos) {
        if (status.isFinished()) {
            throw new IllegalMoveException("Game already finished");
        }

        validateTurn(player);

        board = board.placeSymbol(nextToMove, pos);
        movesCount++;

        if (board.hasWinner(nextToMove)) {
            status = (nextToMove == PlayerSymbol.X) ? GameStatus.X_WON : GameStatus.O_WON;
            checkAchievements(nextToMove);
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

    public void close() {
        this.status = GameStatus.CANCELLED;
    }

    private void checkAchievements(PlayerSymbol winnerSymbol) {
        PlayerId winner = winnerSymbol == PlayerSymbol.X ? playerX : playerO;

        if ((winnerSymbol == PlayerSymbol.X && playerXType == PlayerType.AI) ||
                (winnerSymbol == PlayerSymbol.O && playerOType == PlayerType.AI)) {
            return;
        }

        if (movesCount <= 5) {
            registerEvent(new AchievementUnlockedEvent(sessionId.id(), winner.id(), Achievement.BLIKSEMSNEL, LocalDateTime.now()));
        }

        if (board.isDiagonalWin(winnerSymbol)) {
            registerEvent(new AchievementUnlockedEvent(sessionId.id(), winner.id(), Achievement.RIJ_VAN_DE_DAG, LocalDateTime.now()));
        }

        if (board.countEmptySquares() == 0) {
            registerEvent(new AchievementUnlockedEvent(sessionId.id(), winner.id(), Achievement.LAATSTE_SECONDE, LocalDateTime.now()));
        }
    }



}