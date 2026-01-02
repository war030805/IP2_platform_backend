package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeShopAnalyticsService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.notification.application.NotificationService;
import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.shop.domain.PurchaseRepository;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.GameGenre;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;
import be.kdg.platformbackend.user.domain.NotificationPreference;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.status.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class PurchaseServiceTest {

    private PurchaseRepository purchaseRepository;

    private PurchaseService purchaseService;
    private FacadeUserService userService;
    private FacadeFindByIdOptionalUserService findByIdOptionalUserService;
    private FacadeShopAnalyticsService shopAnalyticsService;
    private GamesService gamesService;
    private NotificationService notificationService;

    private List<GameGenre> genres;


    @BeforeEach
    void setUp() {
        purchaseRepository = mock(PurchaseRepository.class);
        shopAnalyticsService = mock(FacadeShopAnalyticsService.class);
        userService = mock(FacadeUserService.class);
        gamesService=mock(GamesService.class);
        notificationService= mock(NotificationService.class);
        findByIdOptionalUserService= mock(FacadeFindByIdOptionalUserService.class);

        purchaseService = new PurchaseService(
                purchaseRepository,
                shopAnalyticsService,
                userService,
                findByIdOptionalUserService,
                gamesService,
                notificationService
        );

        genres = List.of(GameGenre.values());
    }

    @Nested
    class MakePurchase {
        @Test
        void makePurchase_ShouldCalculateTotalPrice_Correctly() {
            // Arrange
            PurchaseId purchaseId= PurchaseId.random();
            UserId userId = UserId.random();

            Game game1 = new Game(new GameId(UUID.randomUUID()), "Game 1", "blablabla", "",
                    genres, 5, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(10)),null,"", "",10, 5, List.of());
            Game game2 = new Game(new GameId(UUID.randomUUID()), "Game 2", "blablabla", "", genres,
                    2, GameStatus.AVAILABLE, new Money(BigDecimal.valueOf(99.99)),new Money(BigDecimal.valueOf(69.99)),"", "",10, 5, List.of());


            ArgumentCaptor<Purchase> purchaseCaptor = ArgumentCaptor.forClass(Purchase.class);

            // Act
            purchaseService.makePurchase(purchaseId, userId, List.of(game1, game2));

            // Assert
            verify(purchaseRepository).save(purchaseCaptor.capture());

            Purchase savedPurchase = purchaseCaptor.getValue();


            assertEquals(new BigDecimal("79.99"), savedPurchase.getTotalPrice().amount());
        }

        @Test
        void makePurchase_ShouldHandleEmptyGameList() {
            // Arrange
            PurchaseId purchaseId= PurchaseId.random();
            UserId userId = UserId.random();

            ArgumentCaptor<Purchase> purchaseCaptor = ArgumentCaptor.forClass(Purchase.class);

            // Act
            purchaseService.makePurchase(purchaseId, userId, List.of());

            // Arrange
            verify(purchaseRepository, times(1)).save(purchaseCaptor.capture());

            Purchase savedPurchase = purchaseCaptor.getValue();

            assertEquals(purchaseId, savedPurchase.getId());
            assertEquals(userId, savedPurchase.getUserId());
            assertTrue(savedPurchase.getGameIds().isEmpty());
            assertEquals(BigDecimal.ZERO, savedPurchase.getTotalPrice().amount());
            assertNotNull(savedPurchase.getPurchaseDate());
        }
    }

    @Nested
    class CompletePurchase {
        @Test
        void completePurchase_ShouldCompletePurchaseSuccessfully() {
            // Arrange
            User user = new User(new UserId(UUID.randomUUID()), "testName","testName","test@example.com","hi, I'm your test person",1, 10, UserStatus.OFFLINE, LocalDateTime.MIN, NotificationPreference.NONE);

            Game game = new Game(new GameId(UUID.randomUUID()), "Game 1",
                    "blablabla", "", genres, 5, GameStatus.AVAILABLE,
                    new Money(BigDecimal.valueOf(10)),null,"", "",10, 5, List.of());

            var purchase= new Purchase(
                    PurchaseId.random(),
                    user.getId(),
                    List.of(game.getId()),
                    LocalDateTime.now(),
                    Money.of(10),
                    false
            );
            when(purchaseRepository.findById(purchase.getId())).thenReturn(Optional.of(purchase));
            when(findByIdOptionalUserService.findByIdOptional(user.getId())).thenReturn(Optional.of(user));
            when(gamesService.findGamesById(List.of(game.getId()))).thenReturn(List.of(game));

            // Act
            purchaseService.completePurchase(purchase.getId());

            // Assert
            verify(purchaseRepository).save(purchase);
        }

        @Test
        void completePurchase_ShouldThrowNotFound_WhenUserNotFound() {
            // Arrange
            User user = new User(new UserId(UUID.randomUUID()), "testName","testName","test@example.com","hi, I'm your test person",1, 10, UserStatus.OFFLINE, LocalDateTime.MIN, NotificationPreference.NONE);

            Game game = new Game(new GameId(UUID.randomUUID()), "Game 1",
                    "blablabla", "", genres, 5, GameStatus.AVAILABLE,
                    new Money(BigDecimal.valueOf(10)),null,"", "",10, 5, List.of());

            var purchase= new Purchase(
                    PurchaseId.random(),
                    user.getId(),
                    List.of(game.getId()),
                    LocalDateTime.now(),
                    Money.of(10),
                    false
            );
            when(purchaseRepository.findById(purchase.getId())).thenReturn(Optional.of(purchase));
            when(findByIdOptionalUserService.findByIdOptional(user.getId())).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class,
                    () -> purchaseService.completePurchase(purchase.getId()));
        }
    }
}