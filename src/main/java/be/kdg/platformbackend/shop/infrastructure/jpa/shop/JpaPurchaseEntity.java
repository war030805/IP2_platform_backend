package be.kdg.platformbackend.shop.infrastructure.jpa.shop;

import be.kdg.platformbackend.shop.domain.game.Money;
import be.kdg.platformbackend.shop.domain.identifiers.GameId;
import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name="purchases")
public class JpaPurchaseEntity {
    @Id
    @Getter
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String gameIds;

    @Column(nullable = false)
    private LocalDateTime purchaseDate;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    public JpaPurchaseEntity() {
    }

    public JpaPurchaseEntity(UUID id, UUID userId, String gameIds, LocalDateTime purchaseDate, BigDecimal totalPrice) {
        this.id = id;
        this.userId = userId;
        this.gameIds = gameIds;
        this.purchaseDate = purchaseDate;
        this.totalPrice = totalPrice;
    }

    public static JpaPurchaseEntity fromDomain(Purchase purchase) {
        return new JpaPurchaseEntity(
                purchase.getId().id(),
                purchase.getUserId().id(),
                purchase.getGameIds().stream()
                        .map(GameId::id)
                        .map(UUID::toString)
                        .collect(Collectors.joining(",")),
                purchase.getPurchaseDate(),
                purchase.getTotalPrice().amount()
        );
    }

    public Purchase toDomain() {
        return new Purchase(
                new PurchaseId(id),
                new UserId(userId),
                Arrays.stream(gameIds.split(","))
                        .map(UUID::fromString)
                        .map(GameId::new)
                        .toList()
                purchaseDate,
                new Money(totalPrice)
        );
    }
}
