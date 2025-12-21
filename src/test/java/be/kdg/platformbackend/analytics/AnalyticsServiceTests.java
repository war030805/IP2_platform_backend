package be.kdg.platformbackend.analytics;

import be.kdg.platformbackend.analytics.api.dto.GamePurchaseActivityDto;
import be.kdg.platformbackend.analytics.api.dto.UserActivityDto;
import be.kdg.platformbackend.analytics.application.AnalyticsService;
import be.kdg.platformbackend.shared.config.messaging.PlatformMessagingProperties;
import be.kdg.platformbackend.shared.infrastructure.messaging.RabbitMqMessagePublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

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
}