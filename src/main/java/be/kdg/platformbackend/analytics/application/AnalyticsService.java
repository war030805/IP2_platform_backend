package be.kdg.platformbackend.analytics.application;

import be.kdg.platformbackend.analytics.api.dto.GamePurchaseActivityDto;
import be.kdg.platformbackend.analytics.api.dto.UserActivityDto;
import be.kdg.platformbackend.shared.application.FacadeShopAnalyticsService;
import be.kdg.platformbackend.shared.application.FacadeUserAnalyticsService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shared.config.messaging.PlatformMessagingProperties;
import be.kdg.platformbackend.shared.infrastructure.messaging.RabbitMqMessagePublisher;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AnalyticsService implements FacadeUserAnalyticsService, FacadeShopAnalyticsService {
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
        rabbitMqMessagePublisher.publish(messageProperties.getShopAnalytics().getExchange(),
                messageProperties.getShopAnalytics().getGameRevenue().getKey(),dto);
    }

    @Override
    public void sendUserActivityToAnalyticsPlatform(String userId, LocalDateTime timestamp, String GameId, String GameName) {
        UserActivityDto dto = new UserActivityDto(userId, timestamp, GameId, GameName);
        if (dto.userId() == null) {
            throw new IllegalArgumentException("userId is null");
        } else if (dto.timestamp() == null) {
            throw new IllegalArgumentException("timestamp is null");
        }
        rabbitMqMessagePublisher.publish(messageProperties.getUserAnalytics().getExchange(),
                messageProperties.getUserAnalytics().getUserActivity().getKey(),
                dto);
    }
}
