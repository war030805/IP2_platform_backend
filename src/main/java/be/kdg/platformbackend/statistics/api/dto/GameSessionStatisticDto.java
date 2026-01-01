package be.kdg.platformbackend.statistics.api.dto;

import java.time.LocalDateTime;

public record GameSessionStatisticDto(
        int totalGamesPlayed,
        int totalWins,
        int totalLosses,
        int totalDraws,
        LocalDateTime lastPlayed,
        double totalHoursPlayed,
        double totalHoursPlayedAllGames,
        double averageHoursPlayed,
        double totalDaysPlayed
){
}
