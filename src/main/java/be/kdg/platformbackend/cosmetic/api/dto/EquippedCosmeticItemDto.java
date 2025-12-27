package be.kdg.platformbackend.cosmetic.api.dto;

import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticType;

import java.util.UUID;

public record EquippedCosmeticItemDto(UUID id,
                                      String name,
                                      CosmeticType type,
                                      boolean equipped,
                                      String imageUrl,
                                      String primaryColor,
                                      String secondaryColor) {
}
