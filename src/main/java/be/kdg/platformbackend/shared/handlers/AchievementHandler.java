package be.kdg.platformbackend.shared.handlers;

import be.kdg.platformbackend.shared.api.dto.AchievementAcquiredDto;
import be.kdg.platformbackend.shared.application.FacadeAchievementService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AchievementHandler {
    private final FacadeUserService facadeUserService;
    private final FacadeAchievementService facadeAchievementService;

    public AchievementHandler(FacadeUserService facadeUserService, FacadeAchievementService facadeAchievementService) {
        this.facadeUserService = facadeUserService;
        this.facadeAchievementService = facadeAchievementService;
    }

    @RabbitListener(queues = "#{@platformMessagingProperties.achievements.queue}")
    void onAchievementAcquired(AchievementAcquiredDto dto) {
        var achievement = facadeAchievementService.findAchievementByNameAndDescriptionOptional(
                dto.achievementName(),
                dto.achievementDescription()
        ).orElseThrow(() -> new NotFoundException("Achievement not found: " + dto.achievementName()));

        facadeUserService.processAcquiredAchievement(dto, achievement);
    }
}
