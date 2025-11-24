package be.kdg.keepdishesgoing.platformbackend.shop.application;

import be.kdg.keepdishesgoing.platformbackend.shared.domain.DuplicateValuesException;
import be.kdg.keepdishesgoing.platformbackend.shared.domain.NotFoundException;
import be.kdg.keepdishesgoing.platformbackend.shared.domain.UnauthorizedAccessToUserProfile;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.Game;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.GamesRepository;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.UserFavorite;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.UserFavoriteRepository;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.keepdishesgoing.platformbackend.shop.domain.identifiers.UserFavoriteId;
import be.kdg.keepdishesgoing.platformbackend.user.domain.UserId;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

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

    public void unFavoriteGame(UserId userId, UserFavoriteId userFavoriteId) {
        UserFavorite userFavorite = userFavorites.findById(userFavoriteId).orElseThrow(() -> new NotFoundException("game not found"));

        if(!userFavorite.getUserId().equals(userId)) {
            throw new UnauthorizedAccessToUserProfile("UserId is not equal to this userFavorites.");
        }

        this.userFavorites.deleteUserFavorite(userFavorite);
    }
}
