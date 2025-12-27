package be.kdg.platformbackend.cosmetic.domain.cosmetic;

import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
@Getter
public class CosmeticItem {
    @Identity
    private final CosmeticItemId itemId;
    private final String name;
    private final String description;
    private final int price;

    private final CosmeticType cosmeticType;
    private final CosmeticRarity rarity;

    private final CosmeticStyle style;

    public CosmeticItem(CosmeticItemId itemId, String name, String description, int price, CosmeticType cosmeticType, CosmeticRarity rarity, CosmeticStyle style) {
        this.itemId = itemId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.cosmeticType = cosmeticType;
        this.rarity = rarity;
        this.style = style;
    }
}
