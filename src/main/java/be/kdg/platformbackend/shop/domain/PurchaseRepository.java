package be.kdg.platformbackend.shop.domain;

import be.kdg.platformbackend.shop.domain.identifiers.PurchaseId;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;

import java.util.Optional;

public interface PurchaseRepository {
    void save(Purchase purchase);

    Optional<Purchase> findById(PurchaseId purchaseId);
}
