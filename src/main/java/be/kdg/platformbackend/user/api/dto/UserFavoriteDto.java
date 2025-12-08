package be.kdg.platformbackend.user.api.dto;

import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import org.jmolecules.ddd.annotation.Entity;

import java.util.UUID;

@Entity
public record UserFavoriteDto(UUID gameId, UUID userId) {

    public static UserFavoriteDto fromDomain(GameId gameId, UserId userId) {
        return new UserFavoriteDto(gameId.id(), userId.id());
    }
}
