package be.kdg.platformbackend.analytics.api.dto;

import be.kdg.platformbackend.statistics.domain.GameSessionStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record GameSessionActivityDto(@NotNull String userId ,@NotNull String gameId,@NotNull String gameName,@NotNull String sessionId,@NotNull GameSessionStatus gameSessionStatus,@NotNull LocalDateTime starttime,@NotNull LocalDateTime endtime) {
}
