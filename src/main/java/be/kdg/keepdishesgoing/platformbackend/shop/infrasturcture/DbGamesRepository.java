package be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture;

import be.kdg.keepdishesgoing.platformbackend.shop.domain.GamesRepository;
import be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.game.JpaGameEntity;
import be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.game.JpaGameRepository;
import org.springframework.stereotype.Repository;

@Repository
public class DbGamesRepository implements GamesRepository {
    private final JpaGameRepository jpaGameRepository;


    public DbGamesRepository(JpaGameRepository jpaGameRepository) {
        this.jpaGameRepository = jpaGameRepository;
    }
}