package be.kdg.platformbackend.shop.domain;

import be.kdg.platformbackend.shop.domain.game.Achievement;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;

import java.util.List;

public interface AchievementsRepository {

    List<Achievement> findAllByGameId(GameId id);
}
