package be.kdg.platformbackend.shop.domain;


import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GamesRepository {
    void create(Game game);
    List<Game> findAllGames();
    Optional<Game> findById(UUID gameId);

    List<Game> findByAllIds(List<GameId> gamesIds);

    Optional<Game> findByNameExcludeGameId(String name, GameId excludeGameId);

    Optional<Game> findByName(String name);
}
