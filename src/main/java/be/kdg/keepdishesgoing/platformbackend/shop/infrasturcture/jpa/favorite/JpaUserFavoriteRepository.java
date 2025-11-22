package be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.favorite;

import be.kdg.keepdishesgoing.platformbackend.user.domain.UserId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaUserFavoriteRepository extends JpaRepository<JpaUserFavoriteEntity, UUID> {
    List<JpaUserFavoriteEntity> findByUserId(UUID userId);
}
