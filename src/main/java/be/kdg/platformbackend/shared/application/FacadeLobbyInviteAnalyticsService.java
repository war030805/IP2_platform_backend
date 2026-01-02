package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.analytics.domain.socialAnalytics.LobbyInviteStatus;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.SocialAnalyticType;

import java.time.LocalDateTime;

public interface FacadeLobbyInviteAnalyticsService {
    void sendLobbyInviteStatsToAnalyticsPlatform(String lobbyInviteId, LocalDateTime timestamp, LobbyInviteStatus lobbyInviteStatus, SocialAnalyticType socialAnalyticType);
}
