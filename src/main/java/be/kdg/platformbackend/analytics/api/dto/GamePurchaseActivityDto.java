package be.kdg.platformbackend.analytics.api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record GamePurchaseActivityDto(@NotNull String GameId, @NotNull String GameName, @NotNull LocalDateTime timestamp, @NotNull double price) {
}
