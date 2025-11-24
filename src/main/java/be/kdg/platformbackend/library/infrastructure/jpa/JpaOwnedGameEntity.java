package be.kdg.platformbackend.library.infrastructure.jpa;

import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.library.domain.OwnedGameId;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "owned_games")
public class JpaOwnedGameEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID userId;
    @Column(nullable = false)
    private UUID gameId;
    @Column
    private int hoursPlayed;

    protected JpaOwnedGameEntity() {}

    public JpaOwnedGameEntity(UUID id, UUID userId, UUID gameId, int hoursPlayed) {
        this.id = id;
        this.userId = userId;
        this.gameId = gameId;
        this.hoursPlayed = hoursPlayed;
    }

    public OwnedGame toDomain() {
        return new OwnedGame(
                new OwnedGameId(this.id),
                new UserId(this.userId),
                new GameId(this.gameId),
                this.hoursPlayed
        );
    }

    public static JpaOwnedGameEntity fromDomain(OwnedGame ownedGame) {
        return new JpaOwnedGameEntity(
                ownedGame.getId().id(),
                ownedGame.getUserId().id(),
                ownedGame.getGameId().id(),
                ownedGame.getHoursPlayed()
        );
    }

    public void update(OwnedGame ownedGame) {
        this.hoursPlayed = ownedGame.getHoursPlayed();
    }
}
