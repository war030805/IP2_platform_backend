package be.kdg.platformbackend.analytics.api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record UserActivityDto(@NotNull String userId, @NotNull LocalDateTime timestamp, String GameId, String GameName) {
}
