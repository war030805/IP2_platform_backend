package be.kdg.keepdishesgoing.platformbackend.shop.domain;

import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.keepdishesgoing.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.Optional;

public interface UserFavoriteRepository {
    List<UserFavorite> findAllFavoritesFromUser(UserId userId);

    void save(UserFavorite userFavorite);

    Optional<UserFavorite> findByGameId(UserId userId, GameId gameId);

    void deleteUserFavorite(UserFavorite userFavorite);

}
