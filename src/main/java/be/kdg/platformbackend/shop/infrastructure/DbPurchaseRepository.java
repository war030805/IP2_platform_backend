package be.kdg.platformbackend.shop.infrastructure;

import be.kdg.platformbackend.shop.domain.PurchaseRepository;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;
import be.kdg.platformbackend.shop.infrastructure.jpa.shop.JpaPurchaseEntity;
import be.kdg.platformbackend.shop.infrastructure.jpa.shop.JpaPurchaseRepository;
import org.springframework.stereotype.Repository;

@Repository
public class DbPurchaseRepository implements PurchaseRepository {
    private final JpaPurchaseRepository jpaPurchaseRepository;

    public DbPurchaseRepository(JpaPurchaseRepository jpaPurchaseRepository) {
        this.jpaPurchaseRepository = jpaPurchaseRepository;
    }

    @Override
    public void save(Purchase purchase) {
        JpaPurchaseEntity jpaPurchaseEntity = JpaPurchaseEntity.fromDomain(purchase);

        jpaPurchaseRepository.save(jpaPurchaseEntity);
    }
}
