package be.kdg.platformbackend.analytics;

import be.kdg.platformbackend.analytics.api.dto.*;
import be.kdg.platformbackend.analytics.application.AnalyticsService;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.FriendRequestStatus;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.LobbyInviteStatus;
import be.kdg.platformbackend.analytics.domain.socialAnalytics.SocialAnalyticType;
import be.kdg.platformbackend.shared.infrastructure.messaging.RabbitMqMessagePublisher;
import be.kdg.platformbackend.statistics.domain.GameSessionStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
@AutoConfigureMockMvc
class AnalyticsServiceTest {

    @MockitoBean
    private RabbitMqMessagePublisher publisher;

    @Autowired
    private AnalyticsService service;

    @Test
    void sendUserActivity_shouldSendUserActivity() {
        //Arrange
        UserActivityDto dto = new UserActivityDto("user123", LocalDateTime.now(), null, null);

        //Act
        service.sendUserActivityToAnalyticsPlatform(dto.userId(), dto.timestamp(), dto.GameId(), dto.GameName());

        //Assert
        verify(publisher, times(1)).publish(
                "platform_activity",
                "user.activity",
                dto
        );
    }

    @Test
    void sendUserActivity_shouldNotSendUserActivityIfIdIsNull() {
        //Arrange
        UserActivityDto dto = new UserActivityDto(null, LocalDateTime.now(), null, null);

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.sendUserActivityToAnalyticsPlatform(dto.userId(), dto.timestamp(), dto.GameId(), dto.GameName()));
    }

    @Test
    void sendPurchaseActivity_shouldSendPurchaseActivity() {
        //Arrange
        GamePurchaseActivityDto dto = new GamePurchaseActivityDto("3b8a1c4d-7f9a-4e2c-b5d3-f8e9a1b2c3d4", "Open-card-blackjack", LocalDateTime.now(), 25);

        //Act
        service.sendPurchaseActivityToAnalyticsPlatform(dto.GameId(), dto.GameName(), dto.timestamp(), dto.price());

        //Assert
        verify(publisher, times(1)).publish(
                "shop_analytics", "game.revenue", dto
        );
    }

    @Test
    void sendPurchaseActivity_shouldNotSendPurchaseActivityIfIdIsNull() {
        //Arrange
        GamePurchaseActivityDto dto = new GamePurchaseActivityDto(null, "Open-card-blackjack", LocalDateTime.now(), 25);

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.sendPurchaseActivityToAnalyticsPlatform(dto.GameId(), dto.GameName() ,dto.timestamp(), dto.price()));

    }

    @Test
    void sendGameStatsToAnalyticsPlatform_shouldSendGameSessionActivity() {
        //Arrange
        String userId = "user123";
        String gameId = "game456";
        String gameName = "Blackjack";
        String sessionId = "session789";
        GameSessionStatus gameSessionStatus = GameSessionStatus.COMPLETED;
        LocalDateTime starttime = LocalDateTime.now().minusHours(1);
        LocalDateTime endtime = LocalDateTime.now();

        GameSessionActivityDto expectedDto = new GameSessionActivityDto(userId, gameId, gameName, sessionId, gameSessionStatus, starttime, endtime);

        //Act
        service.sendGameStatsToAnalyticsPlatform(userId, gameId, gameName, sessionId, gameSessionStatus, starttime, endtime);

        //Assert
        verify(publisher, times(1)).publish(
                "game_stats",
                "game.stats",
                expectedDto
        );
    }

    @Test
    void sendGameStatsToAnalyticsPlatform_shouldNotSendGameStatsIfUserIdIsNull() {
        //Arrange
        String userId = null;
        String gameId = "game456";
        String gameName = "Blackjack";
        String sessionId = "session789";
        GameSessionStatus gameSessionStatus = GameSessionStatus.COMPLETED;
        LocalDateTime starttime = LocalDateTime.now().minusHours(1);
        LocalDateTime endtime = LocalDateTime.now();

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                service.sendGameStatsToAnalyticsPlatform(userId, gameId, gameName, sessionId, gameSessionStatus, starttime, endtime
                )
        );
    }

    @Test
    void sendGameStatsToAnalyticsPlatform_shouldNotSendGameStatsIfGameIdIsNull() {
        //Arrange
        String userId = "user123";
        String gameId = null;
        String gameName = "Blackjack";
        String sessionId = "session789";
        GameSessionStatus gameSessionStatus = GameSessionStatus.COMPLETED;
        LocalDateTime starttime = LocalDateTime.now().minusHours(1);
        LocalDateTime endtime = LocalDateTime.now();

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                service.sendGameStatsToAnalyticsPlatform(userId, gameId, gameName, sessionId, gameSessionStatus, starttime, endtime)
        );
    }

    @Test
    void sendGameStatsToAnalyticsPlatform_shouldNotSendGameStatsIfSessionIdIsNull() {
        //Arrange
        String userId = "user123";
        String gameId = "game456";
        String gameName = "Blackjack";
        String sessionId = null;
        GameSessionStatus gameSessionStatus = GameSessionStatus.COMPLETED;
        LocalDateTime starttime = LocalDateTime.now().minusHours(1);
        LocalDateTime endtime = LocalDateTime.now();

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                service.sendGameStatsToAnalyticsPlatform(userId, gameId, gameName, sessionId, gameSessionStatus, starttime, endtime)
        );
    }

    @Test
    void sendFriendRequestStatsToAnalyticsPlatform_shouldSendFriendRequestActivity() {
        //Arrange
        String friendRequestId = "request123";
        LocalDateTime timestamp = LocalDateTime.now();
        FriendRequestStatus status = FriendRequestStatus.ACCEPTED;
        SocialAnalyticType socialAnalyticType = SocialAnalyticType.FRIEND_REQUEST;

        FriendRequestActivityDto expectedDto = new FriendRequestActivityDto(
                friendRequestId,
                timestamp,
                status,
                socialAnalyticType
        );

        //Act
        service.sendFriendRequestStatsToAnalyticsPlatform(
                friendRequestId,
                timestamp,
                status,
                socialAnalyticType
        );

        //Assert
        verify(publisher, times(1)).publish(
                "social_analytics",
                "social.friend_request",
                expectedDto
        );
    }

    @Test
    void sendFriendRequestStatsToAnalyticsPlatform_shouldNotSendIfFriendRequestIdIsNull() {
        //Arrange
        String friendRequestId = null;
        LocalDateTime timestamp = LocalDateTime.now();
        FriendRequestStatus status = FriendRequestStatus.ACCEPTED;
        SocialAnalyticType socialAnalyticType = SocialAnalyticType.FRIEND_REQUEST;

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                service.sendFriendRequestStatsToAnalyticsPlatform(
                        friendRequestId,
                        timestamp,
                        status,
                        socialAnalyticType
                )
        );
    }

    @Test
    void sendFriendRequestStatsToAnalyticsPlatform_shouldSendWithRejectedStatus() {
        //Arrange
        String friendRequestId = "request789";
        LocalDateTime timestamp = LocalDateTime.now();
        FriendRequestStatus status = FriendRequestStatus.REJECTED;
        SocialAnalyticType socialAnalyticType = SocialAnalyticType.FRIEND_REQUEST;

        FriendRequestActivityDto expectedDto = new FriendRequestActivityDto(
                friendRequestId,
                timestamp,
                status,
                socialAnalyticType
        );

        //Act
        service.sendFriendRequestStatsToAnalyticsPlatform(
                friendRequestId,
                timestamp,
                status,
                socialAnalyticType
        );

        //Assert
        verify(publisher, times(1)).publish(
                "social_analytics",
                "social.friend_request",
                expectedDto
        );
    }

    @Test
    void sendLobbyInviteStatsToAnalyticsPlatform_shouldSendLobbyInviteActivity() {
        //Arrange
        String lobbyInviteId = "invite123";
        LocalDateTime timestamp = LocalDateTime.now();
        LobbyInviteStatus lobbyInviteStatus = LobbyInviteStatus.ACCEPTED;
        SocialAnalyticType socialAnalyticType = SocialAnalyticType.LOBBY_INVITE;

        LobbyInviteActivityDto expectedDto = new LobbyInviteActivityDto(
                lobbyInviteId,
                timestamp,
                lobbyInviteStatus,
                socialAnalyticType
        );

        //Act
        service.sendLobbyInviteStatsToAnalyticsPlatform(
                lobbyInviteId,
                timestamp,
                lobbyInviteStatus,
                socialAnalyticType
        );

        //Assert
        verify(publisher, times(1)).publish(
                "social_analytics",  // Replace with actual exchange value
                "social.lobby_invite",      // Replace with actual key value
                expectedDto
        );
    }

    @Test
    void sendLobbyInviteStatsToAnalyticsPlatform_shouldNotSendIfLobbyInviteIdIsNull() {
        //Arrange
        String lobbyInviteId = null;
        LocalDateTime timestamp = LocalDateTime.now();
        LobbyInviteStatus lobbyInviteStatus = LobbyInviteStatus.ACCEPTED;
        SocialAnalyticType socialAnalyticType = SocialAnalyticType.LOBBY_INVITE;

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                service.sendLobbyInviteStatsToAnalyticsPlatform(
                        lobbyInviteId,
                        timestamp,
                        lobbyInviteStatus,
                        socialAnalyticType
                )
        );
    }

    @Test
    void sendLobbyInviteStatsToAnalyticsPlatform_shouldSendWithRejectedStatus() {
        //Arrange
        String lobbyInviteId = "invite789";
        LocalDateTime timestamp = LocalDateTime.now();
        LobbyInviteStatus lobbyInviteStatus = LobbyInviteStatus.REJECTED;
        SocialAnalyticType socialAnalyticType = SocialAnalyticType.LOBBY_INVITE;

        LobbyInviteActivityDto expectedDto = new LobbyInviteActivityDto(
                lobbyInviteId,
                timestamp,
                lobbyInviteStatus,
                socialAnalyticType
        );

        //Act
        service.sendLobbyInviteStatsToAnalyticsPlatform(
                lobbyInviteId,
                timestamp,
                lobbyInviteStatus,
                socialAnalyticType
        );

        //Assert
        verify(publisher, times(1)).publish(
                "social_analytics",
                "social.lobby_invite",
                expectedDto
        );
    }

    @Test
    void sendLobbyInviteStatsToAnalyticsPlatform_shouldSendWithExpiredStatus() {
        //Arrange
        String lobbyInviteId = "invite999";
        LocalDateTime timestamp = LocalDateTime.now();
        LobbyInviteStatus lobbyInviteStatus = LobbyInviteStatus.EXPIRED;
        SocialAnalyticType socialAnalyticType = SocialAnalyticType.LOBBY_INVITE;

        LobbyInviteActivityDto expectedDto = new LobbyInviteActivityDto(
                lobbyInviteId,
                timestamp,
                lobbyInviteStatus,
                socialAnalyticType
        );

        //Act
        service.sendLobbyInviteStatsToAnalyticsPlatform(
                lobbyInviteId,
                timestamp,
                lobbyInviteStatus,
                socialAnalyticType
        );

        //Assert
        verify(publisher, times(1)).publish(
                "social_analytics",
                "social.lobby_invite",
                expectedDto
        );
    }
}