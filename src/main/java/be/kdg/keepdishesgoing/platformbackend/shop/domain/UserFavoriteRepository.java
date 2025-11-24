package be.kdg.keepdishesgoing.platformbackend.shop.domain;

import be.kdg.keepdishesgoing.platformbackend.user.domain.UserId;

import java.util.List;

public interface UserFavoriteRepository {
    List<UserFavorite> findAllFavoritesFromUser(UserId userId);

    void save(UserFavorite userFavorite);
}
