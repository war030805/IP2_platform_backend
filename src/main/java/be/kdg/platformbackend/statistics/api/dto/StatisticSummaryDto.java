package be.kdg.platformbackend.statistics.api.dto;

import java.util.List;

public record StatisticSummaryDto(
        int totalGames,
        double totalHoursPlayed,
        int totalAchievementsUnlocked,
        int totalAchievements,
        List<GameStatisticDto> games,
        double totalHoursPlayedAllGames,
        double averageHoursPlayed,
        double totalDaysPlayed,
        GameWinLossDto highestWinLossGame,
        long distinctGamesLast50Sessions
) {
    public record GameStatisticDto(
            String gameId,
            int completion,
            String lastPlayed,
            double hoursPlayed,
            int totalAchievements,
            int unlockedAchievements,
            int wins,
            int losses,
            int draws
    ) {}
    public record GameWinLossDto(
            String gameId,
            String gameName,
            double winLossRatio
    ) {}
}