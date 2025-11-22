package be.kdg.platformbackend.library.domain;

import java.util.Optional;
import java.util.UUID;


public interface OwnedGameRepository {
    void create(OwnedGame ownedGame);
    Optional<OwnedGame> findByGameIdAndUserId(UUID gameId, UUID userId);
    void update(OwnedGame ownedGame);
}
