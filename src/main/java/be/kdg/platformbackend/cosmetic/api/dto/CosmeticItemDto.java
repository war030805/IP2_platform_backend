package be.kdg.platformbackend.cosmetic.api.dto;

import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticItem;

public record CosmeticItemDto(
        String id,
        String name,
        String description,
        int price,
        String type,
        String rarity,
        CosmeticStyleDto style
) {

    public static CosmeticItemDto from(CosmeticItem item) {
        return new CosmeticItemDto(
                item.getItemId().id().toString(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getCosmeticType().name(),
                item.getRarity().name(),
                CosmeticStyleDto.from(item.getStyle())
        );
    }
}
