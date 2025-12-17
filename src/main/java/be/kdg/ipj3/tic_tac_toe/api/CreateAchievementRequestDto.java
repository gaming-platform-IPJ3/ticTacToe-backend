package be.kdg.ipj3.tic_tac_toe.api;

public record CreateAchievementRequestDto(
        String gameName,
        String name,
        String description,
        int points
) {
}
