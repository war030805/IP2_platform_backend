package be.kdg.platformbackend.library.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface OwnedGameRepository {
    void create(OwnedGame ownedGame);
    Optional<OwnedGame> findByGameIdAndUserId(UUID gameId, UUID userId);
    Optional<List<OwnedGame>> findByUserId(UUID userId);
    void update(OwnedGame ownedGame);
}
