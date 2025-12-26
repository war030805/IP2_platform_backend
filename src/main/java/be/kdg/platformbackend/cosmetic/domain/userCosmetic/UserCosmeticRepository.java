package be.kdg.platformbackend.cosmetic.domain.userCosmetic;

import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.UUID;

public interface UserCosmeticRepository {
    boolean existsByIdUserIdAndIdCosmeticItemId(UUID cosmeticId, UserId userId);

    void save(UserCosmetic userCosmetic);

    UserCosmetic findByIdUserIdAndIdCosmeticItemId(UserId userId, UUID cosmeticId);

    List<UserCosmetic> findByUserIdAndType(UserId userId, CosmeticType cosmeticType);

    List<UserCosmetic> findByUserId(UserId userId);

    List<UserCosmetic> findEquippedByUserId(UserId userId);
}
