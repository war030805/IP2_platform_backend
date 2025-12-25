package be.kdg.platformbackend.cosmetic.infrastructure.jpa.cosmeticItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaCosmeticRepository extends JpaRepository<JpaCosmeticItemEntity, UUID> {
}
