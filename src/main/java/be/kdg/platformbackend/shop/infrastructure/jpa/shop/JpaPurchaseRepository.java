package be.kdg.platformbackend.shop.infrasturcture.jpa.shop;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaPurchaseRepository  extends JpaRepository<JpaPurchaseEntity, UUID> {
}
