package be.kdg.platformbackend.shop.domain.game;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.UserFavoriteId;

import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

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
