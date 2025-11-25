package be.kdg.platformbackend.library.application;

import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.library.domain.OwnedGameId;
import be.kdg.platformbackend.library.domain.OwnedGameRepository;
import be.kdg.platformbackend.shared.applicationevents.GamePurchaseEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class OwnedGameListener {
    private final OwnedGameRepository ownedGames;

    public OwnedGameListener(OwnedGameRepository ownedGames) {
        this.ownedGames = ownedGames;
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
    }
}
