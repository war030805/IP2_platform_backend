package be.kdg.platformbackend.library.infrastructure.jpa;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public class JpaOwnedGameId implements Serializable {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Getter
    @Column(name = "game_id", nullable = false)
    private UUID GameId;

    protected JpaOwnedGameId() {
    } // for JPA

    public JpaOwnedGameId(UserId userId, GameId GameId) {
        this.userId = userId.id();
        this.GameId = GameId.id();
    }

}
