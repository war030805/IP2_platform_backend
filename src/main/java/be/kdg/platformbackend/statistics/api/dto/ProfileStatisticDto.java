package be.kdg.platformbackend.statistics.api.dto;

import java.util.UUID;

public record ProfileStatisticDto(
        double totalPlaytime,
        UUID mostPlayedGameId,
        double completion,
        int totalGames
) {
}
