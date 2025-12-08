package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;

public interface BcGamesService {
    Game findGameById(GameId gameId);
}
