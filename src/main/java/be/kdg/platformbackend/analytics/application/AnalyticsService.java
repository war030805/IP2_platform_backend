package be.kdg.platformbackend.analytics.application;

import be.kdg.platformbackend.analytics.api.dto.*;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.FriendRequestStatus;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.LobbyInviteStatus;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.SocialAnalyticType;
import be.kdg.platformbackend.shared.application.*;
import be.kdg.platformbackend.shared.config.messaging.PlatformMessagingProperties;
import be.kdg.platformbackend.shared.infrastructure.messaging.RabbitMqMessagePublisher;
import be.kdg.platformbackend.statistics.domain.GameSessionStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AnalyticsService implements FacadeUserAnalyticsService, FacadeShopAnalyticsService, FacadeGameStatsAnalyticsSercice, FacadeLobbyInviteAnalyticsService, FacadeFriendRequestAnalyticsService {
    private final RabbitMqMessagePublisher rabbitMqMessagePublisher;
    private final PlatformMessagingProperties messageProperties;

    public AnalyticsService(RabbitMqMessagePublisher rabbitMqMessagePublisher, PlatformMessagingProperties messageProperties) {
        this.messageProperties = messageProperties;
        this.rabbitMqMessagePublisher = rabbitMqMessagePublisher;
    }

    @Override
    public void sendPurchaseActivityToAnalyticsPlatform(String GameId, String GameName, LocalDateTime timestamp, double price) {
        GamePurchaseActivityDto dto = new GamePurchaseActivityDto(GameId, GameName, timestamp, price);
        if (dto.GameId() == null) {
            throw new IllegalArgumentException("gameId is null");
        } else if (dto.timestamp() == null) {
            throw new IllegalArgumentException("timestamp is null");
        }
        rabbitMqMessagePublisher.publish(
                messageProperties.getShopAnalytics().getExchange(),
                messageProperties.getShopAnalytics().getGameRevenue().getKey(),
                dto);
    }

    @Override
    public void sendUserActivityToAnalyticsPlatform(String userId, LocalDateTime timestamp, String GameId, String GameName) {
        UserActivityDto dto = new UserActivityDto(userId, timestamp, GameId, GameName);
        if (dto.userId() == null) {
            throw new IllegalArgumentException("userId is null");
        } else if (dto.timestamp() == null) {
            throw new IllegalArgumentException("timestamp is null");
        }
        rabbitMqMessagePublisher.publish(
                messageProperties.getUserAnalytics().getExchange(),
                messageProperties.getUserAnalytics().getUserActivity().getKey(),
                dto);
    }


    @Override
    public void sendGameStatsToAnalyticsPlatform(String userId, String gameId, String gameName, String sessionId, GameSessionStatus gameSessionStatus, LocalDateTime starttime, LocalDateTime endtime) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (gameId == null) {
            throw new IllegalArgumentException("Game ID cannot be null");
        }
        if (sessionId == null) {
            throw new IllegalArgumentException("Session ID cannot be null");
        }
        GameSessionActivityDto dto = new GameSessionActivityDto(userId, gameId, gameName, sessionId, gameSessionStatus, starttime, endtime);
        rabbitMqMessagePublisher.publish(
                messageProperties.getGameStats().getExchange(),
                messageProperties.getGameStats().getKey(),
                dto);
    }

    @Override
    public void sendLobbyInviteStatsToAnalyticsPlatform(String lobbyInviteId, LocalDateTime timestamp, LobbyInviteStatus lobbyInviteStatus, SocialAnalyticType socialAnalyticType) {
        if (lobbyInviteId == null) {
            throw new IllegalArgumentException("lobbyInviteId is null");
        }
        LobbyInviteActivityDto dto = new LobbyInviteActivityDto(lobbyInviteId, timestamp, lobbyInviteStatus, socialAnalyticType);
        rabbitMqMessagePublisher.publish(
                messageProperties.getSocialAnalytics().getExchange(),
                messageProperties.getSocialAnalytics().getLobbyInvite().getKey(),
                dto
        );
    }

    @Override
    public void sendFriendRequestStatsToAnalyticsPlatform(String friendRequestId, LocalDateTime timestamp, FriendRequestStatus status, SocialAnalyticType socialAnalyticType) {
        if (friendRequestId == null) {
            throw new IllegalArgumentException("friendRequestId is null");
        }
        FriendRequestActivityDto dto = new FriendRequestActivityDto(friendRequestId,timestamp,status,socialAnalyticType);
        rabbitMqMessagePublisher.publish(
                messageProperties.getSocialAnalytics().getExchange(),
                messageProperties.getSocialAnalytics().getFriendRequest().getKey(),
                dto
        );

    }
}
