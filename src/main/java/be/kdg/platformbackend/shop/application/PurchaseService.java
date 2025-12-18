package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.shared.application.FacadeShopAnalyticsService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.shop.domain.PurchaseRepository;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static be.kdg.platformbackend.shop.domain.purchase.Purchase.calculateTotalPrice;

@Service
@Transactional
public class PurchaseService {
    private final PurchaseRepository purchases;
    private final FacadeShopAnalyticsService shopAnalyticsService;

    public PurchaseService(PurchaseRepository purchases, FacadeShopAnalyticsService shopAnalyticsService) {
        this.purchases = purchases;
        this.shopAnalyticsService = shopAnalyticsService;
    }

    public Purchase makePurchase(UUID purchaseId, UserId userId, List<Game> games) {
        Purchase purchase = new Purchase(new PurchaseId(purchaseId), userId, games.stream().map(Game::getId).toList(), LocalDateTime.now(), calculateTotalPrice(games));
        this.purchases.save(purchase);
        games.forEach(game -> shopAnalyticsService.sendPurchaseActivityToAnalyticsPlatform(game.getId().toString(),game.getName(),LocalDateTime.now(),game.getPrice().getAmmountAsDouble()));
        return purchase;
    }
}
