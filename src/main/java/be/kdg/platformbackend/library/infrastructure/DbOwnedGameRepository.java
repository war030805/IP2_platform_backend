package be.kdg.platformbackend.library.infrastructure;

import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.library.domain.OwnedGameRepository;
import be.kdg.platformbackend.library.infrastructure.jpa.JpaOwnedGameEntity;
import be.kdg.platformbackend.library.infrastructure.jpa.JpaOwnedGameRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DbOwnedGameRepository implements OwnedGameRepository {

    private final JpaOwnedGameRepository jpaOwnedGameRepository;

    public DbOwnedGameRepository(JpaOwnedGameRepository jpaOwnedGameRepository) {
        this.jpaOwnedGameRepository = jpaOwnedGameRepository;
    }

    @Override
    public Optional<OwnedGame> findByGameIdAndUserId(UUID gameId, UUID userId) {
        return this.jpaOwnedGameRepository.findByGameIdAndUserId(gameId, userId).map(JpaOwnedGameEntity::toDomain);
    }

    @Override
    public Optional<List<OwnedGame>> findByUserId(UUID userId) {
        return this.jpaOwnedGameRepository.findByUserId(userId)
                .map(list -> list.stream()
                        .map(JpaOwnedGameEntity::toDomain)
                        .toList()
                );
    }
}
