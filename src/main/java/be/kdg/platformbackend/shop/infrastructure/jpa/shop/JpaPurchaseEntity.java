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
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="purchases")
public class JpaPurchaseEntity {
    @Id
    @Getter
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @ElementCollection
    private List<UUID> gameIds;

    @Column(nullable = false)
    private LocalDateTime purchaseDate;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    private boolean completed;

    public JpaPurchaseEntity() {
    }

    public JpaPurchaseEntity(UUID id, UUID userId, List<UUID> gameIds, LocalDateTime purchaseDate, BigDecimal totalPrice, boolean completed) {
        this.id = id;
        this.userId = userId;
        this.gameIds = gameIds;
        this.purchaseDate = purchaseDate;
        this.totalPrice = totalPrice;
        this.completed= completed;
    }

    public static JpaPurchaseEntity fromDomain(Purchase purchase) {
        return new JpaPurchaseEntity(
                purchase.getId().id(),
                purchase.getUserId().id(),
                purchase.getGameIds().stream()
                        .map(GameId::id)
                        .toList(),
                purchase.getPurchaseDate(),
                purchase.getTotalPrice().amount(),
                purchase.isCompleted()
        );
    }

    public Purchase toDomain() {
        return new Purchase(
                new PurchaseId(id),
                new UserId(userId),
                gameIds.stream()
                        .map(GameId::new)
                        .toList(),
                purchaseDate,
                new Money(totalPrice),
                completed
        );
    }
}
