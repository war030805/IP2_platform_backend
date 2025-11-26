package be.kdg.platformbackend.shop.domain;

import be.kdg.platformbackend.shop.domain.purchase.Purchase;

public interface PurchaseRepository {
    void save(Purchase purchase);
}
