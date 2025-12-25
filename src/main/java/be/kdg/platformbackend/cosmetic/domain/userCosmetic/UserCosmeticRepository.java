package be.kdg.platformbackend.cosmetic.domain.userCosmetic;

import be.kdg.platformbackend.user.domain.UserId;

import java.util.UUID;

public interface UserCosmeticRepository {
    boolean existsByIdUserIdAndIdCosmeticItemId(UUID cosmeticId, UserId userId);

    void save(UserCosmetic userCosmetic);
}
