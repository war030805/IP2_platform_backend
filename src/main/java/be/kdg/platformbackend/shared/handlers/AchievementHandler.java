package be.kdg.platformbackend.shared.handlers;

import be.kdg.platformbackend.shared.api.dto.AchievementAcquiredDto;
import be.kdg.platformbackend.shared.application.FacadeAchievementService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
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
        Achievement achievement;

        //omdat het schaken geen id meegeeft moet je checken dat de id wel bestaat
        if (dto.achievementId()==null) {
            achievement=facadeAchievementService
                    .findAchievementByNameAndDescriptionOptional(dto.achievementName(), dto.achievementDescription())
                    .orElseThrow(() ->
                            new NotFoundException(
                                    String.format("Achievement not found: %s, %s",
                                            dto.achievementName(),
                                            dto.achievementDescription()))
                    );
        } else {
            var achievementId=new AchievementId(dto.achievementId());
            achievement=facadeAchievementService.findOptionalAchievementById(achievementId)
                    .orElseThrow(achievementId::notFound);
        }

        facadeUserService.processAcquiredAchievement(dto, achievement);
    }
}
