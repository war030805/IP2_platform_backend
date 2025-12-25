package be.kdg.platformbackend.cosmetic.domain.cosmetic;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CosmeticRepository {
    List<CosmeticItem> findAllCosmetics();

    Optional<CosmeticItem> findById(UUID cosmeticId);
}
