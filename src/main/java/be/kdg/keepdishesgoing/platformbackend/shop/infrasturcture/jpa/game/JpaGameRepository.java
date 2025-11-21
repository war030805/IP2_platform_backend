package be.kdg.keepdishesgoing.platformbackend.shop.infrasturcture.jpa.game;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaGameRepository extends JpaRepository<JpaGameEntity, UUID> {
}
