package be.kdg.platformbackend.cosmetic.api.dto;

import be.kdg.platformbackend.cosmetic.domain.CosmeticStyle;

public record CosmeticStyleDto(
        String primaryColor,
        String secondaryColor,
        String imageUrl,
        String cssClass
) {
    public static CosmeticStyleDto from(CosmeticStyle style) {
        if (style == null) return null;

        return new CosmeticStyleDto(
                style.getPrimaryColor(),
                style.getSecondaryColor(),
                style.getImageUrl(),
                style.getCssClass()
        );
    }
}
