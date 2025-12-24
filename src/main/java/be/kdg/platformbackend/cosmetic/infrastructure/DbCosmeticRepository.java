package be.kdg.platformbackend.cosmetic.infrastructure;

import be.kdg.platformbackend.cosmetic.domain.CosmeticItem;
import be.kdg.platformbackend.cosmetic.domain.CosmeticRepository;
import be.kdg.platformbackend.cosmetic.infrastructure.jpa.JpaCosmeticItemEntity;
import be.kdg.platformbackend.cosmetic.infrastructure.jpa.JpaCosmeticRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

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
}
