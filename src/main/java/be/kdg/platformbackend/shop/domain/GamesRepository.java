package be.kdg.platformbackend.shop.domain;


import be.kdg.platformbackend.shop.domain.game.Game;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GamesRepository {
    List<Game> findAllGames();

    Optional<Game> findById(UUID gameId);
}
