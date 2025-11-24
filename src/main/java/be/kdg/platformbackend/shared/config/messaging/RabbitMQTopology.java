package be.kdg.platformbackend.shared.config.messaging;

import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {
    private final PlatformMessagingProperties messagingProperties;

    public RabbitMQTopology(PlatformMessagingProperties messagingProperties) {
        this.messagingProperties = messagingProperties;
    }
}
