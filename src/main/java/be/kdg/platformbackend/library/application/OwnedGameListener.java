package be.kdg.platformbackend.library.application;

import be.kdg.platformbackend.shared.applicationevents.GamePurchaseEvent;
import be.kdg.platformbackend.shop.domain.AchievementsRepository;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.user.domain.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Slf4j
@Component
public class OwnedGameListener {

    private final UserRepository userRepository;
    private final AchievementsRepository achievementsRepository;

    public OwnedGameListener(UserRepository userRepository, AchievementsRepository achievementsRepository) {
        this.userRepository = userRepository;
        this.achievementsRepository = achievementsRepository;
    }


    @TransactionalEventListener
    public void handleGamePurchased(GamePurchaseEvent gamePurchaseEvent) {
        log.error("hallo");
        var user=userRepository.findById(gamePurchaseEvent.getUserId())
                .orElseThrow(gamePurchaseEvent.getUserId()::notFound);

        user.addOwnedGame(gamePurchaseEvent.getGameId());

        List<Achievement> achievements= achievementsRepository
                .findAllByGameId(gamePurchaseEvent.getGameId());

        user.addUserAchievement(achievements);

        userRepository.save(user);
    }
}
