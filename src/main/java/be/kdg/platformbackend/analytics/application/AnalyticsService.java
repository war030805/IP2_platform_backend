package be.kdg.platformbackend.analytics.application;

import be.kdg.platformbackend.analytics.api.dto.UserActivityDto;
import be.kdg.platformbackend.shared.config.messaging.PlatformMessagingProperties;
import be.kdg.platformbackend.shared.infrastructure.messaging.RabbitMqMessagePublisher;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {
    private final RabbitMqMessagePublisher rabbitMqMessagePublisher;
    private final PlatformMessagingProperties messageProperties;

    public AnalyticsService(RabbitMqMessagePublisher rabbitMqMessagePublisher, PlatformMessagingProperties messageProperties) {
        this.messageProperties = messageProperties;
        this.rabbitMqMessagePublisher = rabbitMqMessagePublisher;
    }

    public void sendUserActivityToAnalyticsPlatform(UserActivityDto dto) {
        if (dto.userId() == null) {
            throw new IllegalArgumentException("userId is null");
        } else if (dto.timestamp() == null) {
            throw new IllegalArgumentException("timestamp is null");
        }
        rabbitMqMessagePublisher.publish(messageProperties.getAnalytics().getExchange(),
                messageProperties.getAnalytics().getUserActivity().getKey(),
                dto);

    }
}
