package be.kdg.platformbackend.analytics.api.dto;

import be.kdg.platformbackend.analytics.domain.socialAnalytics.LobbyInviteStatus;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.SocialAnalyticType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record LobbyInviteActivityDto(@NotNull String lobbyInviteId, @NotNull LocalDateTime timestamp, @NotNull LobbyInviteStatus lobbyInviteStatus, @NotNull SocialAnalyticType socialAnalyticType) {
}
