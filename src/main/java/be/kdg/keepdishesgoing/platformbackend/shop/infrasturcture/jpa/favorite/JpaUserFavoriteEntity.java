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
    @ManyToOne
    @JoinColumn(name="user_id", nullable=false)
    private JpaUserEntity user;
    @ManyToOne
    @JoinColumn(name="game_id", nullable=false)
    private JpaGameEntity game;

    public JpaUserFavoriteEntity() {
    }

    public UserFavorite toDomain() {
        return new UserFavorite(
                new UserFavoriteId(id),
                new GameId(game.getId()),
                new UserId(user.getId())
        );
    }
}
