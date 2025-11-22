package be.kdg.platformbackend.shared.handlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AchievementHandler {

    private static final Logger logger = LoggerFactory.getLogger(AchievementHandler.class);


    @RabbitListener(queues = "#{@platformMessagingProperties.achievements.queue}")
    void onAchievementReceived(){
        logger.info("Received achievement received");
    }
}
