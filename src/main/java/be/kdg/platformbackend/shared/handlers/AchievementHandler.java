package be.kdg.platformbackend.shared.handlers;

import be.kdg.platformbackend.shared.api.dto.AchievementAcquiredDto;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.application.AchievementService;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AchievementHandler {
    private final UserService userService;
    private final AchievementService achievementService;

    public AchievementHandler(UserService UserService, AchievementService achievementService) {
        this.userService = UserService;
        this.achievementService = achievementService;
    }

    private static final Logger logger = LoggerFactory.getLogger(AchievementHandler.class);


    @RabbitListener(queues = "#{@platformMessagingProperties.achievements.queue}")
    void onAchievementReceived(AchievementAcquiredDto dto) {
        logger.info("Processing achievement: {}", dto);

        var user = userService.findByIdOptional(new UserId(dto.playerId()))
                .orElseThrow(() -> new NotFoundException("User not found: " + dto.playerId()));

        var achievement = achievementService.findAchievementByNameAndDescriptionOptional(
                dto.achievementName(),
                dto.achievementDescription()
        ).orElseThrow(() -> new NotFoundException("Achievement not found: " + dto.achievementName()));

        UserAchievement ua = user.getUserAchievements().stream()
                .filter(a -> a.getAchievementId().equals(achievement.getId()))
                .findFirst()
                .orElseGet(() -> {
                    UserAchievement created = new UserAchievement(achievement.getId(), 10, dto.unlockedAt());
                    user.getUserAchievements().add(created);
                    return created;
                });

        ua.markAsAcquired(achievement.getMaxProgress());

        userService.save(user);
    }
}
