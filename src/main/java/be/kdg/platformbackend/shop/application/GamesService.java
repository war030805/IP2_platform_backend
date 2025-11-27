package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.library.application.OwnedGameService;
import be.kdg.platformbackend.library.domain.OwnedGame;
import be.kdg.platformbackend.library.domain.OwnedGameId;
import be.kdg.platformbackend.library.domain.OwnedGameRepository;
import be.kdg.platformbackend.lobby.application.LobbyService;
import be.kdg.platformbackend.shared.application.NotificationService;
import be.kdg.platformbackend.shared.domain.DuplicateValuesException;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.UnauthorizedAccessToUserProfile;
import be.kdg.platformbackend.shop.domain.PurchaseRepository;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.GamesRepository;
import be.kdg.platformbackend.shop.domain.game.UserFavorite;
import be.kdg.platformbackend.shop.domain.UserFavoriteRepository;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static be.kdg.platformbackend.shop.domain.purchase.Purchase.calculateTotalPrice;

@Service
@Transactional
public class GamesService {
    private final GamesRepository games;
    private final UserFavoriteRepository userFavorites;
    private final UserService users;

    private final PurchaseService purchases;
    private final OwnedGameService ownedGames;

    private final NotificationService notifications;

    private final LobbyService lobbyService;

    public GamesService(GamesRepository games, UserFavoriteRepository userFavorites, UserService users,
                        PurchaseService purchases, OwnedGameService ownedGames, NotificationService notifications,
                        LobbyService lobbyService) {
        this.games = games;
        this.userFavorites = userFavorites;
        this.users = users;
        this.purchases = purchases;
        this.ownedGames = ownedGames;
        this.notifications = notifications;
        this.lobbyService = lobbyService;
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

    public void completePurchase(UUID purchaseId, String customerEmail, List<UUID> gameIds) {
        var user = users.findByUserEmail(customerEmail).orElseThrow(() -> new NotFoundException("user not found"));

        var games = findGamesById(gameIds);

        ownedGames.addGamesToLibrary(user.getId(), games);

        purchases.makePurchase(purchaseId, user.getId(), games);

        notifications.sendPurchaseConfirmation("axelwillems50@gmail.com", games);
    }

    public Game startGame(GameId gameId, UserId userId) {
        lobbyService.create(gameId, userId);

        return games.findById(gameId.id())
                .orElseThrow(gameId::notFound);
    }
}
