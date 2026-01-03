package be.kdg.platformbackend.shop.application;

import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeShopAnalyticsService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.notification.application.NotificationService;
import be.kdg.platformbackend.shop.domain.PurchaseRepository;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.shop.domain.purchase.PaymentResponse;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;
import be.kdg.platformbackend.user.domain.UserId;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static be.kdg.platformbackend.shop.domain.purchase.Purchase.calculateTotalPrice;

@Slf4j
@Service
@Transactional
public class PurchaseService {
    private final PurchaseRepository purchases;
    private final FacadeShopAnalyticsService shopAnalyticsService;
    private final FacadeUserService userService;
    private final FacadeFindByIdOptionalUserService findByIdOptionalUserService;
    private final GamesService gamesService;
    private final NotificationService notifications;


    @Value("${stripe.succes.url}")
    private String succesUrl;

    @Value("${stripe.error.url}")
    private String errorUrl;


    public PurchaseService(PurchaseRepository purchases, FacadeShopAnalyticsService shopAnalyticsService, FacadeUserService userService, FacadeFindByIdOptionalUserService findByIdOptionalUserService, GamesService gamesService, NotificationService notifications) {
        this.purchases = purchases;
        this.shopAnalyticsService = shopAnalyticsService;
        this.userService = userService;
        this.findByIdOptionalUserService = findByIdOptionalUserService;
        this.gamesService = gamesService;
        this.notifications = notifications;
    }

    public void makePurchase(PurchaseId purchaseId, UserId userId, List<Game> games) {
        Purchase purchase = new Purchase(purchaseId, userId, games.stream().map(Game::getId).toList(), LocalDateTime.now(), calculateTotalPrice(games), false);
        this.purchases.save(purchase);
    }

    public PaymentResponse createCheckoutSession(UserId userId, List<GameId> gameIds) {
        log.info("createCheckoutSession");
        var user = findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(userId::notFound);

        var games = gamesService.findGamesById(gameIds);

        var lineItems = games.stream()
                .map(game -> {
                    BigDecimal priceToUse = (game.getReducedPrice() != null && game.getReducedPrice().amount() != null)
                            ? game.getReducedPrice().amount()
                            : (game.getPrice() != null && game.getPrice().amount() != null)
                            ? game.getPrice().amount()
                            : BigDecimal.ZERO;

                    long unitAmount = priceToUse.multiply(BigDecimal.valueOf(100)).longValueExact();
                    return SessionCreateParams.LineItem.builder()
                            .setQuantity(1L)
                            .setPriceData(
                                    SessionCreateParams.LineItem.PriceData.builder()
                                            .setCurrency("eur")
                                            .setUnitAmount(unitAmount)
                                            .setProductData(
                                                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                            .setName(game.getName())
                                                            .build()
                                            )
                                            .build()
                            )
                            .build();
                }).toList();

        var purchaseId = new PurchaseId(UUID.randomUUID());

        SessionCreateParams.Builder paramBuilder = SessionCreateParams.builder()
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.BANCONTACT)
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(String.format("%s?orderId=%s", succesUrl, purchaseId.id()))
                .setCancelUrl(String.format("%s?failed=true", errorUrl))
                .setCustomerEmail(user.getEmail())
                .setClientReferenceId(purchaseId.id().toString())
                .putMetadata("gameIds", gameIds.stream()
                        .map(g -> g.id().toString())
                        .collect(Collectors.joining(","))
                );

        lineItems.forEach(paramBuilder::addLineItem);

        makePurchase(purchaseId, userId, games);

        Session session;
        try {
            session = Session.create(paramBuilder.build());
        } catch (StripeException e) {
            log.error(e.getCode(), e);
            throw new RuntimeException(e);
        }
        return new PaymentResponse(session.getId(), session.getUrl());
    }

    public void completePurchase(PurchaseId purchaseId) {
        Purchase purchase=purchases.findById(purchaseId)
                        .orElseThrow(purchaseId::notFound);

        var userId= purchase.getUserId();

        var user= findByIdOptionalUserService.findByIdOptional(userId)
                        .orElseThrow(userId::notFound);

        userService.addOwnedGames(user.getId(), purchase.getGameIds());

        var games= gamesService.findGamesById(purchase.getGameIds());

        games.forEach(game -> shopAnalyticsService.sendPurchaseActivityToAnalyticsPlatform(game.getId().toString(),game.getName(),LocalDateTime.now(),game.getPrice().getAmmountAsDouble()));


        purchase.complete();

        purchases.save(purchase);

        notifications.sendPurchaseConfirmation(user, games);

        findByIdOptionalUserService.saveUserWithNotifications(user);
    }

    public void handleEvent(Event event) {
        log.info("handleEvent");
        log.info(event.getType());
        if ("checkout.session.completed".equals(event.getType())) {
            log.info("checkout.session.completed");
            Session session = (Session) event.getDataObjectDeserializer().getObject().orElseThrow();
            completePurchase(PurchaseId.fromSession(session));
        }
    }

    public boolean isCompleted(PurchaseId purchaseId, UserId userId) {
        var purchase=purchases.findById(purchaseId)
                .orElseThrow(purchaseId::notFound);

        purchase.isBuyer(userId);

        return purchase.isCompleted();
    }
}
