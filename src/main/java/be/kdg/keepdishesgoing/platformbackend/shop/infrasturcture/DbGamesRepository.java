package be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture;

import be.kdg.keepdishesgoing.platformbackend.shop.domain.Game;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.GamesRepository;
import be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.game.JpaGameEntity;
import be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.game.JpaGameRepository;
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
    public List<Game> findAllGames() {
        List<JpaGameEntity> jpaGameEntities = jpaGameRepository.findAll();
        return jpaGameEntities.stream().map(JpaGameEntity::toDomain).toList();
    }

    @Override
    public Optional<Game> findById(UUID gameId) {
        return jpaGameRepository.findById(gameId).map(JpaGameEntity::toDomain);
    }
}