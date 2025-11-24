package be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.favorite;

import be.kdg.keepdishesgoing.platformbackend.shop.domain.UserFavorite;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.UserFavoriteId;
import be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.game.JpaGameEntity;
import be.kdg.keepdishesgoing.platformbackend.user.domain.User;
import be.kdg.keepdishesgoing.platformbackend.user.domain.UserId;
import be.kdg.keepdishesgoing.platformbackend.user.infrastructure.jpa.JpaUserEntity;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "user_favorites")
public class JpaUserFavoriteEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID userId;
    @Column(nullable = false)
    private UUID gameId;

    public JpaUserFavoriteEntity() {
    }

    public JpaUserFavoriteEntity(UUID id, UUID userId, UUID gameId) {
        this.id = id;
        this.userId = userId;
        this.gameId = gameId;
    }

    public static JpaUserFavoriteEntity fromDomain(UserFavorite userFavorite) {
        return new JpaUserFavoriteEntity(
                userFavorite.getId().id(),
                userFavorite.getUserId().id(),
                userFavorite.getGameId().id()
        );
    }

    public UserFavorite toDomain() {
        return new UserFavorite(
                new UserFavoriteId(id),
                new GameId(gameId),
                new UserId(userId)
        );
    }
}
