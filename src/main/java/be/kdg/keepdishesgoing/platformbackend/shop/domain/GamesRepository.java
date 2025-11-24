package be.kdg.keepdishesgoing.platformbackend.shop.domain;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GamesRepository {
    List<Game> findAllGames();

    Optional<Game> findById(UUID gameId);
}
