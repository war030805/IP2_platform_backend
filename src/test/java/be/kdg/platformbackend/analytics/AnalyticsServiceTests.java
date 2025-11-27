package be.kdg.platformbackend.analytics;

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
        UserActivityDto dto = new UserActivityDto("user123", LocalDateTime.now());

        //Act
        service.sendUserActivityToAnalyticsPlatform(dto);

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
        UserActivityDto dto = new UserActivityDto(null, LocalDateTime.now());

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.sendUserActivityToAnalyticsPlatform(dto));
    }
}