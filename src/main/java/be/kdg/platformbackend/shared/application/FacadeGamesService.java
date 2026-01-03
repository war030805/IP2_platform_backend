package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;

import java.util.List;
import java.util.Optional;

public interface FacadeGamesService {
    Optional<Game> findGameByIdOptional(GameId gameId);

    Optional<Game> findGameByNameOptional(String s);

    List<Game> getAllGamesByIds(List<GameId> userGameIds);
}
