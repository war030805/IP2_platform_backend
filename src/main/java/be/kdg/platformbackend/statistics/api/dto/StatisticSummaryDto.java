package be.kdg.platformbackend.statistics.api.dto;

import java.util.List;

public record StatisticSummaryDto(
        int totalSessions,
        int totalHoursPlayed,
        int totalUnlockedAchievements,
        int totalAchievements,
        List<GameStatisticDto> gameStatistics
){

    public record GameStatisticDto(String gameId,
                                   int completionPercentage,
                                   String lastPlayed,
                                   int totalAchievements,
                                   int unlockedAchievements
    ) {
    }
}