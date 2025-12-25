package be.kdg.platformbackend.cosmetic.infrastructure;

import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticItem;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.platformbackend.cosmetic.infrastructure.jpa.cosmeticItem.JpaCosmeticItemEntity;
import be.kdg.platformbackend.cosmetic.infrastructure.jpa.cosmeticItem.JpaCosmeticRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DbCosmeticRepository implements CosmeticRepository {
    private final JpaCosmeticRepository jpaCosmeticRepository;

    public DbCosmeticRepository(JpaCosmeticRepository jpaCosmeticRepository) {
        this.jpaCosmeticRepository = jpaCosmeticRepository;
    }

    @Override
    public List<CosmeticItem> findAllCosmetics() {
        return jpaCosmeticRepository.findAll()
                .stream()
                .map(JpaCosmeticItemEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<CosmeticItem> findById(UUID cosmeticId) {
        return jpaCosmeticRepository.findById(cosmeticId)
                .map(JpaCosmeticItemEntity::toDomain);
    }
}
