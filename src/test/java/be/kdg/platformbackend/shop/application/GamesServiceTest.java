package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.library.application.OwnedGameService;
import be.kdg.platformbackend.lobby.application.LobbyService;
import be.kdg.platformbackend.shared.application.NotificationService;
import be.kdg.platformbackend.shared.domain.DuplicateValuesException;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shared.domain.UnauthorizedAccessToUserProfile;
import be.kdg.platformbackend.shop.domain.GamesRepository;
import be.kdg.platformbackend.shop.domain.UserFavoriteRepository;
import be.kdg.platformbackend.shop.domain.game.*;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.UserFavoriteId;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GamesServiceTest {
    private GamesRepository gamesRepository;
    private UserFavoriteRepository userFavoriteRepository;
    private UserService userService;
    private PurchaseService purchaseService;
    private OwnedGameService ownedGameService;
    private NotificationService notificationService;
    private LobbyService lobbyService;


    private GamesService gamesService;

    private List<GameGenre> genres;

    @BeforeEach
    void setUp() {
        gamesRepository = mock(GamesRepository.class);
        userFavoriteRepository = mock(UserFavoriteRepository.class);
        userService = mock(UserService.class);
        purchaseService = mock(PurchaseService.class);
        ownedGameService = mock(OwnedGameService.class);
        notificationService = mock(NotificationService.class);
        lobbyService = mock(LobbyService.class);


        gamesService = new GamesService(
                gamesRepository,
                userFavoriteRepository,
                userService,
                purchaseService,
                ownedGameService,
                notificationService,
                lobbyService
        );
        genres = List.of(GameGenre.values());

    }

    // Get All Games
    @Test
    void getAllGames_ShouldReturnAllGames() {
        Game game1 = new Game(new GameId(UUID.randomUUID()), "Game 1", "blablabla", "", genres, 5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(10)),null, "");
        Game game2 = new Game(new GameId(UUID.randomUUID()), "Game 2", "blablabla", "", genres, 2, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(99.99)),new Money(BigDecimal.valueOf(69.99)),"");
        when(gamesRepository.findAllGames()).thenReturn(List.of(game1, game2));

        List<Game> result = gamesService.getAllGames();

        assertEquals(2, result.size());
        assertTrue(result.contains(game1));
        assertTrue(result.contains(game2));
    }

    //Find game by id
    @Test
    void findGameById_ShouldReturnGame_WhenFound() {
        UUID gameId = UUID.randomUUID();
        Game game = new Game(new GameId(UUID.randomUUID()), "Game 1", "blablabla", "", genres, 5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(10)),null,"");
        when(gamesRepository.findById(gameId)).thenReturn(Optional.of(game));

        Game result = gamesService.findGameById(new GameId(gameId));

        assertEquals(game, result);
    }

    @Test
    void findGameById_ShouldThrowNotFound_WhenNotFound() {
        UUID gameId = UUID.randomUUID();
        when(gamesRepository.findById(gameId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> gamesService.findGameById(new GameId(gameId)));
    }

    //add userFavorite
    @Test
    void addUserFavorite_ShouldAddFavorite_WhenNotDuplicate() {
        UserId userId = new UserId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        UserFavorite favorite = new UserFavorite(new UserFavoriteId(UUID.randomUUID()),gameId, userId);

        when(userFavoriteRepository.findAllFavoritesFromUser(userId)).thenReturn(List.of());

        gamesService.addUserFavorite(favorite);

        verify(userFavoriteRepository).save(favorite);
    }

    @Test
    void addUserFavorite_ShouldThrowDuplicate_WhenAlreadyFavorited() {
        UserId userId = new UserId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        UserFavorite favorite = new UserFavorite(new UserFavoriteId(UUID.randomUUID()),gameId, userId);

        when(userFavoriteRepository.findAllFavoritesFromUser(userId))
                .thenReturn(List.of(favorite));

        assertThrows(DuplicateValuesException.class, () -> gamesService.addUserFavorite(favorite));
    }

    //unfavorite a game
    @Test
    void unFavoriteGame_ShouldRemoveFavorite_WhenUserMatches() {
        UserId userId = new UserId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        UserFavorite favorite = new UserFavorite(new UserFavoriteId(UUID.randomUUID()),gameId, userId);

        when(userFavoriteRepository.findByGameId(userId, gameId)).thenReturn(Optional.of(favorite));

        gamesService.unFavoriteGame(userId, gameId);

        verify(userFavoriteRepository).deleteUserFavorite(favorite);
    }

    @Test
    void unFavoriteGame_ShouldThrowNotFound_WhenFavoriteNotFound() {
        UserId userId = new UserId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        when(userFavoriteRepository.findByGameId(userId, gameId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> gamesService.unFavoriteGame(userId, gameId));
    }

    @Test
    void unFavoriteGame_ShouldThrowUnauthorized_WhenUserDoesNotMatch() {
        UserId userId = new UserId(UUID.randomUUID());
        UserId otherUserId = new UserId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());
        UserFavorite favorite = new UserFavorite(new UserFavoriteId(UUID.randomUUID()),gameId, otherUserId);

        when(userFavoriteRepository.findByGameId(userId, gameId)).thenReturn(Optional.of(favorite));

        assertThrows(UnauthorizedAccessToUserProfile.class, () -> gamesService.unFavoriteGame(userId, gameId));
    }

    //complete a purchase
    @Test
    void completePurchase_ShouldCompletePurchaseSuccessfully() {
        UUID purchaseId = UUID.randomUUID();
        String email = "test@example.com";
        UUID gameId = UUID.randomUUID();

        User user = new User(new UserId(UUID.randomUUID()), "testName","testName","test@example.com","hi, I'm your test person", null);

        Game game = new Game(new GameId(UUID.randomUUID()), "Game 1", "blablabla", "", genres, 5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(10)),null,"");

        when(userService.findByUserEmail(email)).thenReturn(Optional.of(user));
        when(gamesRepository.findById(gameId)).thenReturn(Optional.of(game));

        gamesService.completePurchase(purchaseId, email, List.of(gameId));

        verify(ownedGameService).addGamesToLibrary(user.getId(), List.of(game));
        verify(purchaseService).makePurchase(purchaseId, user.getId(), List.of(game));
        verify(notificationService).sendPurchaseConfirmation(email, List.of(game));
    }

    @Test
    void completePurchase_ShouldThrowNotFound_WhenUserNotFound() {
        UUID purchaseId = UUID.randomUUID();
        String email = "notfound@example.com";
        UUID gameId = UUID.randomUUID();

        when(userService.findByUserEmail(email)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> gamesService.completePurchase(purchaseId, email, List.of(gameId)));
    }
}