package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.api.dto.UserAchievementDto;
import be.kdg.platformbackend.shop.domain.AchievementsRepository;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.userAchievent.UserAchievement;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class AchievementService {
    private final FacadeUserService userService;
    private final AchievementsRepository achievementsRepository;

    public AchievementService(FacadeUserService userService, AchievementsRepository achievementsRepository) {
        this.userService = userService;
        this.achievementsRepository = achievementsRepository;
    }

    public List<UserAchievementDto> getAllAchievementsByGameAndUser(UserId userId, GameId gameId) {
        var achievements= achievementsRepository.findAllByGameId(gameId);

        if (achievements.isEmpty()) {
            return List.of();
        }
        Map<AchievementId, UserAchievement> userAchievements= achievements
                .stream()
                .map(a -> userService.getAllUserAchievementsByGameAndUserOptional(a.getId(), userId)
                        .orElseThrow(() -> NotFoundException.notFoundForCompoundKey(a.getId(), userId)))
                .collect(Collectors.toMap(
                        UserAchievement::getAchievementId,
                        ua -> ua
                ));

        return achievements.stream()
                .map(a -> {
                    UserAchievement userAchievement= userAchievements.get(a.getId());
                    return UserAchievementDto.fromDomain(a,userAchievement);
                })
                .toList();
    }
}
