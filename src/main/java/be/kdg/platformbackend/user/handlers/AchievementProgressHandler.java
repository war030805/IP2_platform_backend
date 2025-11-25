package be.kdg.platformbackend.user.handlers;


import be.kdg.platformbackend.achievement.domain.achievement.AchievementId;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.events.AchievementProgressEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AchievementProgressHandler {
    private static final Logger log = LoggerFactory.getLogger(AchievementProgressHandler.class);

    private final UserService userService;

    public AchievementProgressHandler(UserService userService) {
        this.userService = userService;
    }

    @RabbitListener(queues = "#{@platformMessagingProperties.achievementProgress.queue}")
    void onUpdateFoodOrderMessageReceived(AchievementProgressEvent achievementProgressEvent) {
        userService.updateAchievementProgress(
                new UserId(achievementProgressEvent.playerId()),
                new AchievementId(achievementProgressEvent.achievementId()),
                achievementProgressEvent.currentProgress()
                );

    }
}
