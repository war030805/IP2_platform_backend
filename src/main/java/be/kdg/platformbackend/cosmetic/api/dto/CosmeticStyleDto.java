package be.kdg.platformbackend.cosmetic.api.dto;

import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticStyle;

public record CosmeticStyleDto(
        String primaryColor,
        String secondaryColor,
        String imageUrl
) {
    public static CosmeticStyleDto from(CosmeticStyle style) {
        if (style == null) return null;

        return new CosmeticStyleDto(
                style.getPrimaryColor(),
                style.getSecondaryColor(),
                style.getImageUrl()
        );
    }
}
