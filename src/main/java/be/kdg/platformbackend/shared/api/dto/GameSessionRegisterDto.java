package be.kdg.platformbackend.shared.api.dto;

import be.kdg.platformbackend.statistics.domain.GameSessionStatus;

import java.util.List;
import java.util.UUID;

public record GameSessionRegisterDto(
        UUID gameSessionId,
        UUID gameId,
        String gameName,
        List<UUID> playerIds,
        String startTime,
        String endTime,
        UUID winnerPlayerId,
        GameSessionStatus status
) {
}
