package be.kdg.keepdishesgoing.platformbackend.shop.domain;

import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.UserFavoriteId;
import be.kdg.keepdishesgoing.platformbackend.user.domain.User;
import be.kdg.keepdishesgoing.platformbackend.user.domain.UserId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

import java.util.UUID;

@Entity
public class UserFavorite {
    @Identity
    @Getter
    private final UserFavoriteId id;

    @Getter
    private GameId gameId;

    @Getter
    private UserId userId;

    public UserFavorite(UserFavoriteId id, GameId gameId, UserId userId) {
        this.id = id;
        this.gameId = gameId;
        this.userId = userId;
    }
}
