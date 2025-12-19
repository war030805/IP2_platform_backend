package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shared.application.NotificationService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.GamesRepository;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class GamesService implements FacadeGamesService {
    private final GamesRepository games;
    private final FacadeUserService users;

    private final PurchaseService purchases;

    private final NotificationService notifications;


    public GamesService(GamesRepository games, FacadeUserService users,
                        PurchaseService purchases, NotificationService notifications) {
        this.games = games;
        this.users = users;
        this.purchases = purchases;
        this.notifications = notifications;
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

    public List<Game> findGamesById(List<UUID> gameIds) {
        return gameIds.stream()
                .map(id -> findGameById(new GameId(id)))
                .collect(Collectors.toList());
    }

    public Purchase completePurchase(UUID purchaseId, String customerEmail, List<UUID> gameIds) {
        var user = users.findByUserEmailOptional(customerEmail).orElseThrow(() -> new NotFoundException("user not found"));

        var games = findGamesById(gameIds);

        users.addOwnedGames(user.getId(), gameIds.stream()
                .map(GameId::new)
                .toList());

        var purchase = purchases.makePurchase(purchaseId, user.getId(), games);

        users.makePurchaseGames(
                user.getId(),
                games.stream()
                        .flatMap(g -> g.getAchievements().stream())
                        .toList()
        );
        notifications.sendPurchaseConfirmation(customerEmail, games);
        return purchase;
    }


    public List<Game> getAllGamesByIds(List<GameId> gamesIds) {
        return games.findByAllIds(gamesIds);
    }

    public Optional<Game> findGameByNameExcludeGameId(String name, GameId excludeGameId) {
        return games.findByNameExcludeGameId(name, excludeGameId);
    }
}
