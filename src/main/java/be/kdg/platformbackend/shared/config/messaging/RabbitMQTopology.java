package be.kdg.platformbackend.shared.config.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {
    private final PlatformMessagingProperties messagingProperties;

    public RabbitMQTopology(PlatformMessagingProperties messagingProperties) {
        this.messagingProperties = messagingProperties;
    }

    @Bean
    public Queue achievementQueue() {
        return new Queue(messagingProperties.getAchievements().getQueue(), true); // true = durable
    }
}
