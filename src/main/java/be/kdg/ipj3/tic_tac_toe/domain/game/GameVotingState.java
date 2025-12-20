package be.kdg.ipj3.tic_tac_toe.domain.game;

import lombok.Getter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
public class GameVotingState {
    private final Set<UUID> playAgainVotes = new HashSet<>();
    private final Set<UUID> leaveVotes = new HashSet<>();

    public void votePlayAgain(UUID playerId) {
        playAgainVotes.add(playerId);
        leaveVotes.remove(playerId);
    }

    public void voteLeave(UUID playerId) {
        leaveVotes.add(playerId);
        playAgainVotes.remove(playerId);
    }

    public int getPlayAgainCount() {
        return playAgainVotes.size();
    }

    public int getLeaveCount() {
        return leaveVotes.size();
    }

    public boolean bothPlayersVotedPlayAgain() {
        return playAgainVotes.size() >= 2;
    }

    public boolean anyPlayerVotedLeave() {
        return leaveVotes.size() > 0;
    }

    public void clear() {
        playAgainVotes.clear();
        leaveVotes.clear();
    }
}