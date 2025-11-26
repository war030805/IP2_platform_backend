package be.kdg.platformbackend.shop.infrasturcture;

import be.kdg.platformbackend.shop.domain.PurchaseRepository;
import be.kdg.platformbackend.shop.domain.purchase.Purchase;
import be.kdg.platformbackend.shop.infrasturcture.jpa.shop.JpaPurchaseEntity;
import be.kdg.platformbackend.shop.infrasturcture.jpa.shop.JpaPurchaseRepository;
import org.springframework.stereotype.Repository;

@Repository
public class DbPurchaseRepository implements PurchaseRepository {
    private final JpaPurchaseRepository jpaPurchaseRepository;

    public DbPurchaseRepository(JpaPurchaseRepository jpaPurchaseRepository) {
        this.jpaPurchaseRepository = jpaPurchaseRepository;
    }

    @Override
    public void save(Purchase purchase) {
        JpaPurchaseEntity jpaPurchaseEntity = new JpaPurchaseEntity();

        jpaPurchaseRepository.save(jpaPurchaseEntity);
    }
}
