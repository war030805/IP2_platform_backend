package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.analytics.application.AnalyticsService;
import be.kdg.platformbackend.shared.application.FacadeGamesService;
import be.kdg.platformbackend.shared.application.FacadeShopAnalyticsService;
import be.kdg.platformbackend.shop.domain.PurchaseRepository;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.game.GameGenre;
import be.kdg.platformbackend.shop.domain.game.GameStatus;
import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;
import be.kdg.platformbackend.user.domain.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class PurchaseServiceTest {


    private PurchaseRepository purchaseRepository;
    private PurchaseService purchaseService;

    private List<GameGenre> genres;


    @BeforeEach
    void setUp() {
        purchaseRepository = mock(PurchaseRepository.class);
        FacadeShopAnalyticsService facadeShopAnalyticsService = mock(FacadeShopAnalyticsService.class);
        purchaseService = new PurchaseService(purchaseRepository, facadeShopAnalyticsService);

        genres = List.of(GameGenre.values());
    }

    @Test
    void makePurchase_ShouldCalculateTotalPrice_Correctly() {
        // Arrange
        UUID purchaseId = UUID.randomUUID();
        UserId userId = new UserId(UUID.randomUUID());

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
        UUID purchaseId = UUID.randomUUID();
        UserId userId = new UserId(UUID.randomUUID());

        ArgumentCaptor<Purchase> purchaseCaptor = ArgumentCaptor.forClass(Purchase.class);

        // Act
        purchaseService.makePurchase(purchaseId, userId, List.of());

        // Arrange
        verify(purchaseRepository, times(1)).save(purchaseCaptor.capture());

        Purchase savedPurchase = purchaseCaptor.getValue();

        assertEquals(new PurchaseId(purchaseId), savedPurchase.getId());
        assertEquals(userId, savedPurchase.getUserId());
        assertTrue(savedPurchase.getGameIds().isEmpty());
        assertEquals(BigDecimal.ZERO, savedPurchase.getTotalPrice().amount());
        assertNotNull(savedPurchase.getPurchaseDate());
    }
}