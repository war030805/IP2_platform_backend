package be.kdg.platformbackend.cosmetic.domain.cosmetic;

import lombok.Getter;
import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
@Getter
public class CosmeticStyle {
    private final String primaryColor;
    private final String secondaryColor;
    private final String imageUrl;

    public CosmeticStyle(String primaryColor, String secondaryColor, String imageUrl) {
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.imageUrl = imageUrl;
    }
}
