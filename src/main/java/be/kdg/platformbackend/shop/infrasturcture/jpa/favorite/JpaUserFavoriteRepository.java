package be.kdg.platformbackend.shop.infrasturcture.jpa.favorite;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaUserFavoriteRepository extends JpaRepository<JpaUserFavoriteEntity, UUID> {
    List<JpaUserFavoriteEntity> findByUserId(UUID userId);

    Optional<JpaUserFavoriteEntity> findByUserIdAndGameId(UUID userId, UUID gameId);
}
