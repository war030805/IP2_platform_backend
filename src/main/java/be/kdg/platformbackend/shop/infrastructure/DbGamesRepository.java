package be.kdg.platformbackend.shop.infrastructure;

import be.kdg.platformbackend.shop.domain.GamesRepository;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaGameEntity;
import be.kdg.platformbackend.shop.infrastructure.jpa.game.JpaGameRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DbGamesRepository implements GamesRepository {
    private final JpaGameRepository jpaGameRepository;


    public DbGamesRepository(JpaGameRepository jpaGameRepository) {
        this.jpaGameRepository = jpaGameRepository;
    }

    @Override
    public void create(Game game) {
        jpaGameRepository.save(JpaGameEntity.fromDomain(game));
    }

    @Override
    public List<Game> findAllGames() {
        List<JpaGameEntity> jpaGameEntities = jpaGameRepository.findAll();
        return jpaGameEntities.stream().map(JpaGameEntity::toDomain).toList();
    }

    @Override
    public Optional<Game> findById(UUID gameId) {
        return jpaGameRepository.findById(gameId).map(JpaGameEntity::toDomain);
    }

    @Override
    public List<Game> findByAllIds(List<GameId> gamesIds) {
        return jpaGameRepository.findAllById(
                gamesIds.stream()
                        .map(GameId::id)
                        .toList()
                ).stream()
                .map(JpaGameEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Game> findByNameExcludeGameId(String name, GameId excludeGameId) {
        return jpaGameRepository.findByNameAndIdNot(name, excludeGameId.id()).map(JpaGameEntity::toDomain);
    }

    @Override
    public Optional<Game> findByName(String name) {
        return jpaGameRepository.findByName(name).map(JpaGameEntity::toDomain);
    }
}