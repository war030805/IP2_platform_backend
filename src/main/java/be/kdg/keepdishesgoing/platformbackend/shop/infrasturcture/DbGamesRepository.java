package be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture;

import be.kdg.keepdishesgoing.platformbackend.shop.domain.Game;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.GamesRepository;
import be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.game.JpaGameEntity;
import be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.game.JpaGameRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class DbGamesRepository implements GamesRepository {
    private final JpaGameRepository jpaGameRepository;


    public DbGamesRepository(JpaGameRepository jpaGameRepository) {
        this.jpaGameRepository = jpaGameRepository;
    }

    @Override
    public List<Game> findAllGames() {
        List<JpaGameEntity> jpaGameEntities = jpaGameRepository.findAll();
        if(jpaGameEntities == null) return null;
        return jpaGameEntities.stream().map(JpaGameEntity::toDomain).toList();
    }
}