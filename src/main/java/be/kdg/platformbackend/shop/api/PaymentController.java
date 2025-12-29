package be.kdg.platformbackend.shop.api;

import be.kdg.platformbackend.shop.application.PurchaseService;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.shop.domain.purchase.PaymentResponse;
import be.kdg.platformbackend.user.domain.UserId;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@Slf4j
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PurchaseService purchaseService;


    @Value("${stripe.webhook.secret}")
    private String endpointSecret;


    public PaymentController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }


    @PostMapping("/create-checkout-session")
    public PaymentResponse createCheckoutSession(
            @AuthenticationPrincipal Jwt token,
            @RequestBody List<String> gameIds
    ) {
        return purchaseService.createCheckoutSession(UserId.createFromToken(token),gameIds.stream()
                .map(s -> new GameId(UUID.fromString(s)))
                .toList());
    }

    @PostMapping("/paid")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader
    ) {
        log.info("paid in");
        try {
            log.info("paid in {}", endpointSecret);
            Event event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
            purchaseService.handleEvent(event);
            return ResponseEntity.ok("");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("");
        }
    }

    @GetMapping("/{purchaseId}")
    public ResponseEntity<Boolean> isCompleted(
            @PathVariable UUID purchaseId,
            @AuthenticationPrincipal Jwt token
    ) {
        var userId=UserId.createFromToken(token);
        return ResponseEntity.ok(purchaseService.isCompleted(new PurchaseId(purchaseId), userId));
    }
}

