package be.kdg.platformbackend.shop.infrastructure;

import be.kdg.platformbackend.shop.domain.game.UserFavorite;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.infrastructure.jpa.favorite.JpaUserFavoriteEntity;
import be.kdg.platformbackend.shop.infrastructure.jpa.favorite.JpaUserFavoriteRepository;
import be.kdg.platformbackend.shop.domain.UserFavoriteRepository;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbUserFavoritesRepository implements UserFavoriteRepository {
    private final JpaUserFavoriteRepository jpaUserFavoriteRepository;

    public DbUserFavoritesRepository(JpaUserFavoriteRepository jpaUserFavoriteRepository) {
        this.jpaUserFavoriteRepository = jpaUserFavoriteRepository;
    }

    @Override
    public List<UserFavorite> findAllFavoritesFromUser(UserId userId) {
        return jpaUserFavoriteRepository.findByUserId(userId.id()).stream().map(JpaUserFavoriteEntity::toDomain).toList();
    }

    @Override
    public void save(UserFavorite userFavorite) {
        JpaUserFavoriteEntity jpaUserFavoriteEntity = JpaUserFavoriteEntity.fromDomain(userFavorite);

        jpaUserFavoriteRepository.save(jpaUserFavoriteEntity);
    }

    @Override
    public Optional<UserFavorite> findByGameId(UserId userId, GameId gameId) {
        return jpaUserFavoriteRepository.findByUserIdAndGameId(userId.id(),gameId.id()).map(JpaUserFavoriteEntity::toDomain);
    }

    @Override
    public void deleteUserFavorite(UserFavorite userFavorite) {
        jpaUserFavoriteRepository.delete(JpaUserFavoriteEntity.fromDomain(userFavorite));
    }
}
