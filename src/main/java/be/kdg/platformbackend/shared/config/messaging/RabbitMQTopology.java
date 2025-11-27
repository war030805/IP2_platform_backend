package be.kdg.platformbackend.shared.config.messaging;

import org.springframework.amqp.core.*;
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

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(messagingProperties.getExchange());
    }

    @Bean
    public Queue achievementProgressQueue() {
        return QueueBuilder.durable(messagingProperties.getAchievementProgress().getQueue()).build();
    }

    @Bean
    Binding foodOrderconfirmationToOrderExchangeBinding() {
        return BindingBuilder.bind(achievementProgressQueue()).to(exchange()).with(messagingProperties.getAchievementProgress().getKey());
    }
}
