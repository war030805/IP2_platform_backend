package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.shared.domain.DuplicateValuesException;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.UnauthorizedAccessToUserProfile;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.GamesRepository;
import be.kdg.platformbackend.shop.domain.game.UserFavorite;
import be.kdg.platformbackend.shop.domain.UserFavoriteRepository;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional
public class GamesService {
    private final GamesRepository games;
    private final UserFavoriteRepository userFavorites;

    public GamesService(GamesRepository games, UserFavoriteRepository userFavorites) {
        this.games = games;
        this.userFavorites = userFavorites;
    }

    public List<Game> getAllGames() {
        return this.games.findAllGames();
    }

    public Game findGameById(GameId gameId) {
        return this.games.findById(gameId.id()).orElseThrow(() -> new NotFoundException("game not found"));
    }

    public List<UserFavorite> getAllUserFavorites(UserId userId) {
        return this.userFavorites.findAllFavoritesFromUser(userId);
    }

    public void addUserFavorite(UserFavorite userFavorite) {
        var userFavorites = this.getAllUserFavorites(userFavorite.getUserId());
        if(userFavorites.stream().map(UserFavorite::getGameId).anyMatch(game -> game.equals(userFavorite.getGameId()))) {
            throw new DuplicateValuesException("Game already favorited!");
        }

        this.userFavorites.save(userFavorite);
    }

    public void unFavoriteGame(UserId userId, GameId gameId) {
        UserFavorite userFavorite = userFavorites.findByGameId(userId,gameId).orElseThrow(() -> new NotFoundException("game not found"));

        if(!userFavorite.getUserId().equals(userId)) {
            throw new UnauthorizedAccessToUserProfile("UserId is not equal to this userFavorites.");
        }

        this.userFavorites.deleteUserFavorite(userFavorite);
    }

    public List<Game> findGamesById(List<UUID> gameIds) {
        return gameIds.stream()
                .map(id -> findGameById(new GameId(id)))
                .collect(Collectors.toList());
    }
}
