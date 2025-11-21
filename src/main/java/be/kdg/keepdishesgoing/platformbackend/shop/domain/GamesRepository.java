package be.kdg.keepdishesgoing.platformbackend.shop.domain;

import java.util.List;

public interface GamesRepository {
    List<Game> findAllGames();
}
