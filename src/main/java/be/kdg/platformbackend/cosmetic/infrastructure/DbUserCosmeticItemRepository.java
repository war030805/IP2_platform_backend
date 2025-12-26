package be.kdg.platformbackend.cosmetic.infrastructure;

import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.platformbackend.cosmetic.domain.userCosmetic.UserCosmetic;
import be.kdg.platformbackend.cosmetic.domain.userCosmetic.UserCosmeticRepository;
import be.kdg.platformbackend.cosmetic.infrastructure.jpa.userCosmeticItem.JpaUserCosmeticItemEntity;
import be.kdg.platformbackend.cosmetic.infrastructure.jpa.userCosmeticItem.JpaUserCosmeticItemRepository;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class DbUserCosmeticItemRepository implements UserCosmeticRepository {
    private final JpaUserCosmeticItemRepository jpaUserCosmeticItemRepository;

    public DbUserCosmeticItemRepository(JpaUserCosmeticItemRepository jpaUserCosmeticItemRepository) {
        this.jpaUserCosmeticItemRepository = jpaUserCosmeticItemRepository;
    }

    @Override
    public void save(UserCosmetic userCosmetic) {
        jpaUserCosmeticItemRepository.save(JpaUserCosmeticItemEntity.fromDomain(userCosmetic));
    }

    @Override
    public boolean existsByIdUserIdAndIdCosmeticItemId(UUID cosmeticId, UserId userId) {
        return jpaUserCosmeticItemRepository.existsByIdUserIdAndIdCosmeticItemId(cosmeticId, userId.id());
    }

    @Override
    public UserCosmetic findByIdUserIdAndIdCosmeticItemId(UserId userId, UUID cosmeticId) {
        var entity = jpaUserCosmeticItemRepository.findByIdUserIdAndIdCosmeticItemId(userId.id(), cosmeticId);
        return JpaUserCosmeticItemEntity.toDomain(entity);
    }

    @Override
    public List<UserCosmetic> findByUserIdAndType(UserId userId, CosmeticType cosmeticType) {
        var entities = jpaUserCosmeticItemRepository.findByIdUserIdAndCosmeticType(userId.id(), cosmeticType);
        return entities.stream()
                .map(JpaUserCosmeticItemEntity::toDomain)
                .toList();
    }

    @Override
    public List<UserCosmetic> findByUserId(UserId userId) {
        return jpaUserCosmeticItemRepository.findByIdUserId(userId.id())
                .stream()
                .map(JpaUserCosmeticItemEntity::toDomain)
                .toList();
    }

    @Override
    public List<UserCosmetic> findEquippedByUserId(UserId userId) {
        return jpaUserCosmeticItemRepository.findByIdUserIdAndEquippedIsTrue(userId.id())
                .stream()
                .map(JpaUserCosmeticItemEntity::toDomain)
                .toList();
    }
}
