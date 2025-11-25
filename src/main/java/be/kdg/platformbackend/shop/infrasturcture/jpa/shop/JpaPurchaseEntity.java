package be.kdg.platformbackend.shop.infrasturcture.jpa.shop;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="purchases")
public class JpaPurchaseEntity {
    @Id
    @Getter
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private UUID gameId;

    @Column(nullable = false)
    private LocalDateTime purchaseDate;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    public JpaPurchaseEntity() {
    }
}
