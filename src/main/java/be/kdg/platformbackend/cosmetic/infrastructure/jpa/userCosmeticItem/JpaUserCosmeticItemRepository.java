package be.kdg.platformbackend.cosmetic.infrastructure.jpa.userCosmeticItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaUserCosmeticItemRepository extends JpaRepository<JpaUserCosmeticItemEntity, JpaUserCosmeticItemId> {
    boolean existsByIdUserIdAndIdCosmeticItemId(
            UUID userId,
            UUID cosmeticItemId
    );}
