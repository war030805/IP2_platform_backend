package be.kdg.keepdishesgoing.platformbackend.shop.application;

import be.kdg.keepdishesgoing.platformbackend.shop.domain.GamesRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class GamesService {
    private final GamesRepository gamesRepository;

    public GamesService(GamesRepository gamesRepository) {
        this.gamesRepository = gamesRepository;
    }

    public void getAllGames() {
    }
}
