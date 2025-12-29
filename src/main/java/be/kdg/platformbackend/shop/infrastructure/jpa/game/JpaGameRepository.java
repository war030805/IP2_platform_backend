package be.kdg.platformbackend.shop.infrastructure.jpa.game;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaGameRepository extends JpaRepository<JpaGameEntity, UUID> {
    Optional<JpaGameEntity> findByNameAndIdNot(String name, UUID id);

    Optional<JpaGameEntity> findByName(String name);
}
