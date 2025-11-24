package be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.favorite;

import aj.org.objectweb.asm.commons.Remapper;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.keepdishesgoing.platformbackend.user.domain.UserId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaUserFavoriteRepository extends JpaRepository<JpaUserFavoriteEntity, UUID> {
    List<JpaUserFavoriteEntity> findByUserId(UUID userId);

    Optional<JpaUserFavoriteEntity> findByUserIdAndGameId(UUID userId, UUID gameId);
}
