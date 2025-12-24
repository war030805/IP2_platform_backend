package be.kdg.platformbackend.cosmetic.domain;

import java.util.List;

public interface CosmeticRepository {
    List<CosmeticItem> findAllCosmetics();
}
