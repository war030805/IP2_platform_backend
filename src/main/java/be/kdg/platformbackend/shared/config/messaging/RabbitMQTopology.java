package be.kdg.platformbackend.shared.config.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {
    private final PlatformMessagingProperties messagingProperties;

    public RabbitMQTopology(PlatformMessagingProperties messagingProperties) {
        this.messagingProperties = messagingProperties;
    }

    @Bean
    TopicExchange platformExchange() {
        return new TopicExchange(messagingProperties.getExchange());
    }

    @Bean
    TopicExchange analyticsExchange() {
        return new TopicExchange(messagingProperties.getUserAnalytics().getExchange());
    }

    @Bean
    Queue achievementQueue() {
        return new Queue(messagingProperties.getAchievements().getQueue(), true);
    }

    @Bean
    Binding achievementBinding() {
        return BindingBuilder.bind(achievementQueue())
                .to(platformExchange())
                .with(messagingProperties.getAchievements().getKey());
    }

    @Bean
    Queue achievementProgressQueue() {
        return new Queue(messagingProperties.getAchievementProgress().getQueue(), true);
    }

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(messagingProperties.getExchange());
    }

    @Bean
    Binding foodOrderconfirmationToOrderExchangeBinding() {
        return BindingBuilder.bind(achievementProgressQueue()).to(exchange()).with(messagingProperties.getAchievementProgress().getKey());
    }

    @Bean
    Binding achievementProgressBinding() {
        return BindingBuilder.bind(achievementProgressQueue())
                .to(platformExchange())
                .with(messagingProperties.getAchievementProgress().getKey());
    }

    @Bean
    Queue gameRegistrationQueue() {
        return new Queue(messagingProperties.getGameRegistration().getQueue(), true);
    }

    @Bean
    Binding gameRegistrationBinding() {
        return BindingBuilder.bind(gameRegistrationQueue())
                .to(platformExchange())
                .with(messagingProperties.getGameRegistration().getKey());
    }

    @Bean
    Queue gameSessionQueue() {
        return new Queue(messagingProperties.getGameSession().getQueue(), true);
    }

    @Bean
    Binding gameSessionBinding() {
        return BindingBuilder.bind(gameSessionQueue())
                .to(platformExchange())
                .with(messagingProperties.getGameSession().getKey());
    }
}
