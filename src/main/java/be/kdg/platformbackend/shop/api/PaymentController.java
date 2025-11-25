package be.kdg.platformbackend.shop.api;

import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.domain.game.Game;
import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.shop.domain.purchase.PaymentResponse;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.UserId;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static be.kdg.platformbackend.shop.domain.purchase.Purchase.calculateTotalPrice;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final UserService userService;
    private final GamesService gamesService;

    @Value("${stripe.succes.url}")
    private String succesUrl;

    @Value("${stripe.error.url}")
    private String errorUrl;

    public PaymentController(UserService userService, GamesService gamesService) {
        this.userService = userService;
        this.gamesService = gamesService;
    }


    @PostMapping("/create-checkout-session")
    public PaymentResponse createCheckoutSession(
            @AuthenticationPrincipal Jwt token,
            @RequestBody List<String> gameIds
    ) throws StripeException {

        var user = userService.findById(UUID.fromString(token.getSubject()));

        var games = gamesService.findGamesById(
                gameIds.stream().map(UUID::fromString).toList()
        );

        var totalPrice = calculateTotalPrice(games);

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

        // todo: nog bewaren via service
        var purchase = new Purchase(
                new PurchaseId(UUID.randomUUID()),
                new UserId(UUID.fromString(token.getSubject())),
                games.stream().map(Game::getId).toList(),
                LocalDateTime.now(),
                totalPrice
        );

        SessionCreateParams.Builder paramBuilder = SessionCreateParams.builder()
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.BANCONTACT)
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(
                        String.format("%s?orderId=%s", succesUrl, purchase.getId().id())
                )
                .setCancelUrl(errorUrl)
                .setCustomerEmail(user.getEmail());

        lineItems.forEach(paramBuilder::addLineItem);

        Session session = Session.create(paramBuilder.build());

        return new PaymentResponse(session.getId(), session.getUrl());
    }
}

