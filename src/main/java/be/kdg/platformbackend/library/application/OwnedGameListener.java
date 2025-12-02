package be.kdg.platformbackend.library.application;

import be.kdg.platformbackend.shared.applicationevents.GamePurchaseEvent;
import be.kdg.platformbackend.shop.domain.AchievementsRepository;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.user.domain.UserRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class OwnedGameListener {
    private final UserRepository userRepository;
    private final AchievementsRepository achievementsRepository;

    public OwnedGameListener(UserRepository userRepository, AchievementsRepository achievementsRepository) {
        this.userRepository = userRepository;
        this.achievementsRepository = achievementsRepository;
    }


    @EventListener
    @Transactional
    public void handleGamePurchased(GamePurchaseEvent gamePurchaseEvent) {
        var user=userRepository.findById(gamePurchaseEvent.getGameId().id())
                .orElseThrow(gamePurchaseEvent.getUserId()::notFound);

        user.addOwnedGame(gamePurchaseEvent.getGameId());

        List<Achievement> achievements= achievementsRepository
                .findAllByGameId(gamePurchaseEvent.getGameId());

        user.addUserAchievement(achievements);

        userRepository.save(user);
    }
}
