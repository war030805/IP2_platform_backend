package be.kdg.platformbackend.cosmetic.domain;

import lombok.Getter;
import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
@Getter
public class CosmeticStyle {
    private final String primaryColor;
    private final String secondaryColor;
    private final String imageUrl;
    private final String cssClass;

    public CosmeticStyle(String primaryColor, String secondaryColor, String imageUrl, String cssClass) {
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.imageUrl = imageUrl;
        this.cssClass = cssClass;
    }
}
