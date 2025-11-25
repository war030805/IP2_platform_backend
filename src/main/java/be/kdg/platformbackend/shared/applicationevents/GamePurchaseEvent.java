package be.kdg.platformbackend.shared.applicationevents;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class GamePurchaseEvent extends ApplicationEvent {

    private final UserId userId;
    private final GameId gameId;

    public GamePurchaseEvent(Object source, UserId userId, GameId gameId) {
        super(source);
        this.userId = userId;
        this.gameId = gameId;
    }

}
