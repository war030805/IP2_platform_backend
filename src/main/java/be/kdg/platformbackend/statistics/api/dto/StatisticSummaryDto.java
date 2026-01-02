package be.kdg.platformbackend.statistics.api.dto;

import java.util.List;

public record StatisticSummaryDto(
        int totalGames,
        int totalHoursPlayed,
        int totalAchievementsUnlocked,
        int totalAchievements,
        List<GameStatisticDto> games,
        double totalHoursPlayedAllGames,
        double averageHoursPlayed,
        double totalDaysPlayed,
        GameWinLossDto highestWinLossGame
) {
    public record GameStatisticDto(
            String gameId,
            int completion,
            String lastPlayed,
            int totalAchievements,
            int unlockedAchievements
    ) {}
    public record GameWinLossDto(
            String gameId,
            String gameName,
            double winLossRatio
    ) {}
}