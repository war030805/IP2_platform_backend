package be.kdg.platformbackend.shop.domain.identifiers;

import org.springframework.util.Assert;

import java.util.UUID;

public record PurchaseId(UUID id) {
    public PurchaseId {
        Assert.notNull(id, "PurchaseId must not be null");
    }
}
