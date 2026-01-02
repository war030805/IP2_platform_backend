package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.shared.application.FacadeAchievementService;
import be.kdg.platformbackend.shop.domain.AchievementsRepository;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.AchievementId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AchievementService implements FacadeAchievementService {
    private final AchievementsRepository achievementsRepository;

    public AchievementService(AchievementsRepository achievementsRepository) {
        this.achievementsRepository = achievementsRepository;
    }

    public List<Achievement>getAllAchievementsByGame(GameId gameId) {
        return achievementsRepository.findAllByGameId(gameId);
    }

    @Override
    public Optional<Achievement> findAchievementByNameAndDescriptionOptional(String name, String description) {
        return achievementsRepository.findAchievementByNameAndDescriptionOptional(name, description);
    }

    @Override
    public Optional<Achievement> findOptionalAchievementById(AchievementId achievementId) {
        return achievementsRepository.findByAchievementId(achievementId);
    }

    public Achievement getAchievementById(AchievementId achievementId) {
        return achievementsRepository.findByAchievementId(achievementId)
                .orElseThrow(achievementId::notFound);

    }

    @Override
    public int getTotalCount(GameId gameId) {
        return achievementsRepository.countByGameId(gameId);
    }
}
