package be.kdg.keepdishesgoing.platformbackend.shop.application;

import be.kdg.keepdishesgoing.platformbackend.shop.api.dto.GameDto;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.Game;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.GamesRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GamesService {
    private final GamesRepository games;

    public GamesService(GamesRepository games) {
        this.games = games;
    }

    public List<Game> getAllGames() {
        return this.games.findAllGames();
    }
}
