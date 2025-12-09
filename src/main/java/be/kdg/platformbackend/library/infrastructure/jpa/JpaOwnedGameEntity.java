package be.kdg.platformbackend.library.infrastructure.jpa;

import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "owned_games")
public class JpaOwnedGameEntity {
    @EmbeddedId
    @Getter
    private JpaOwnedGameId id;
    @Column
    private int hoursPlayed;

    protected JpaOwnedGameEntity() {}

    public JpaOwnedGameEntity(UserId userId, GameId gameId, int hoursPlayed) {
        id= new JpaOwnedGameId(userId, gameId);
        this.hoursPlayed = hoursPlayed;
    }

    public OwnedGame toDomain() {
        return new OwnedGame(
                new GameId(id.getGameId()),
                this.hoursPlayed
        );
    }

    public static JpaOwnedGameEntity fromDomain(OwnedGame ownedGame, User user) {
        return new JpaOwnedGameEntity(
                user.getId(),
                ownedGame.getGameId(),
                ownedGame.getHoursPlayed()
        );
    }

    public void update(OwnedGame ownedGame) {
        this.hoursPlayed = ownedGame.getHoursPlayed();
    }
}
