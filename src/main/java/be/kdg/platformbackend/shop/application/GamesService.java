package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.GamesRepository;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GamesService implements FacadeGamesService {
    private final GamesRepository games;


    public GamesService(GamesRepository games) {
        this.games = games;
    }


    public void create(Game game) {
        this.games.create(game);
    }

    public List<Game> getAllGames() {
        return this.games.findAllGames();
    }

    public Game findGameById(GameId gameId) {
        return this.games.findById(gameId.id()).orElseThrow(() -> new NotFoundException("game not found"));
    }

    @Override
    public Optional<Game> findGameByIdOptional(GameId gameId) {
        return games.findById(gameId.id());
    }

    public List<Game> findGamesById(List<GameId> gameIds) {
        return gameIds.stream()
                .map(this::findGameById)
                .toList();
    }

    @Override
    public List<Game> getAllGamesByIds(List<GameId> gamesIds) {
        return games.findByAllIds(gamesIds);
    }

    public Optional<Game> findGameByNameExcludeGameId(String name, GameId excludeGameId) {
        return games.findByNameExcludeGameId(name, excludeGameId);
    }

    @Override
    public Optional<Game> findGameByNameOptional(String name) {
        return games.findByName(name);
    }
}
