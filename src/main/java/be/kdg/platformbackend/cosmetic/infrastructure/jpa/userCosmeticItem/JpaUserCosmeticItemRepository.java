package be.kdg.platformbackend.cosmetic.infrastructure.jpa.userCosmeticItem;

import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface JpaUserCosmeticItemRepository extends JpaRepository<JpaUserCosmeticItemEntity, JpaUserCosmeticItemId> {
    boolean existsByIdUserIdAndIdCosmeticItemId(
            UUID userId,
            UUID cosmeticItemId
    );

    JpaUserCosmeticItemEntity findByIdUserIdAndIdCosmeticItemId(UUID userId, UUID cosmeticItemId);

    @Query("SELECT u FROM JpaUserCosmeticItemEntity u WHERE u.id.userId = :userId AND u.id.cosmeticItemId IN " +
            "(SELECT c.id FROM JpaCosmeticItemEntity c WHERE c.type = :cosmeticType)")
    List<JpaUserCosmeticItemEntity> findByIdUserIdAndCosmeticType(UUID userId, CosmeticType cosmeticType);

    List<JpaUserCosmeticItemEntity> findByIdUserId(UUID id);

    List<JpaUserCosmeticItemEntity> findByIdUserIdAndEquippedIsTrue(UUID userId);
}
