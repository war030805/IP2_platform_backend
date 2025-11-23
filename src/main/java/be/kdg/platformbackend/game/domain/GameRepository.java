package be.kdg.platformbackend.game.domain;

import be.kdg.platformbackend.achievement.domain.achievement.Achievement;

import java.util.Optional;
import java.util.UUID;

public interface GameRepository {

    Optional<Game> findById(UUID id);
}
