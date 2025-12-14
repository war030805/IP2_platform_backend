package be.kdg.platformbackend.shop.api;

import be.kdg.platformbackend.shop.application.GamesService;
import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.shop.domain.purchase.PaymentResponse;
import be.kdg.platformbackend.user.application.UserService;
import be.kdg.platformbackend.user.domain.UserId;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final UserService userService;
    private final GamesService gamesService;

    @Value("${stripe.succes.url}")
    private String succesUrl;

    @Value("${stripe.error.url}")
    private String errorUrl;

    @Value("${stripe.webhook.secret}")
    private String endpointSecret;


    public PaymentController(UserService userService, GamesService gamesService) {
        this.userService = userService;
        this.gamesService = gamesService;
    }


    @PostMapping("/create-checkout-session")
    public PaymentResponse createCheckoutSession(
            @AuthenticationPrincipal Jwt token,
            @RequestBody List<String> gameIds
    ) throws StripeException {

        var userId=UserId.createFromToken(token);
        var user = userService.findByIdOptional(userId)
                .orElseThrow(userId::notFound);

        var games = gamesService.findGamesById(
                gameIds.stream().map(UUID::fromString).toList()
        );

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
                .setSuccessUrl(String.format("%s?orderId=%s", succesUrl, purchaseId))
                .setCancelUrl(String.format("%s?failed=true", errorUrl))
                .setCustomerEmail(user.getEmail())
                .setClientReferenceId(purchaseId.toString())
                .putMetadata("gameIds", String.join(",", gameIds));

        lineItems.forEach(paramBuilder::addLineItem);

        Session session = Session.create(paramBuilder.build());

        return new PaymentResponse(session.getId(), session.getUrl());
    }

    @PostMapping("/paid")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader
    ) {
        try {
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);

            if ("checkout.session.completed".equals(event.getType())) {
                Session session = (Session) event.getDataObjectDeserializer().getObject().orElseThrow();

                String gameIdsStr = session.getMetadata().get("gameIds");
                List<UUID> gameIds = Arrays.stream(gameIdsStr.split(","))
                        .map(UUID::fromString)
                        .toList();

                UUID purchaseId = UUID.randomUUID();

                gamesService.completePurchase(purchaseId, session.getCustomerEmail(), gameIds);
            }

            return ResponseEntity.ok("");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("");
        }
    }
}

