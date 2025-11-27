package be.kdg.platformbackend.library.application;

import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.library.domain.OwnedGameId;
import be.kdg.platformbackend.library.domain.OwnedGameRepository;
import be.kdg.platformbackend.shared.applicationevents.GamePurchaseEvent;
import be.kdg.platformbackend.shop.domain.AchievementsRepository;
import be.kdg.platformbackend.shop.domain.GamesRepository;
import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaAchievementEntity;
import be.kdg.platformbackend.user.domain.UserRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
public class OwnedGameListener {
    private final OwnedGameRepository ownedGames;
    private final UserRepository userRepository;
    private final AchievementsRepository achievementsRepository;

    public OwnedGameListener(OwnedGameRepository ownedGames, UserRepository userRepository) {
        this.ownedGames = ownedGames;
        this.userRepository = userRepository;
    }


    @EventListener
    @Transactional
    public void handleGamePurchased(GamePurchaseEvent gamePurchaseEvent) {
        this.ownedGames.create(new OwnedGame(
                new OwnedGameId(UUID.randomUUID()),
                gamePurchaseEvent.getUserId(),
                gamePurchaseEvent.getGameId(),
                0
        ));
        var user=userRepository.findById(gamePurchaseEvent.getGameId().id())
                .orElseThrow(gamePurchaseEvent.getUserId()::notFound);

        List<Achievement> achievements= achievementsRepository
                .findAllByGameId(gamePurchaseEvent.getGameId());

        user.addUserAchievent(achievements);
    }
}
