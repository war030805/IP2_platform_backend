package be.kdg.platformbackend.cosmetic.infrastructure.jpa;

import be.kdg.platformbackend.cosmetic.domain.CosmeticItem;
import be.kdg.platformbackend.cosmetic.domain.CosmeticRarity;
import be.kdg.platformbackend.cosmetic.domain.CosmeticStyle;
import be.kdg.platformbackend.cosmetic.domain.CosmeticType;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "cosmetic_items")
public class JpaCosmeticItemEntity {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String description;
    @Column(nullable = false)
    private int price;
    @Enumerated(EnumType.STRING)
    private CosmeticType type;
    @Enumerated(EnumType.STRING)
    private CosmeticRarity rarity;
    private String primaryColor;
    private String secondaryColor;
    private String imageUrl;
    private String cssClass;

    protected JpaCosmeticItemEntity() {
    } // for JPA

    public JpaCosmeticItemEntity(UUID id, String name, String description, int price, CosmeticType type, CosmeticRarity rarity, String primaryColor, String secondaryColor, String imageUrl, String cssClass) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.type = type;
        this.rarity = rarity;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.imageUrl = imageUrl;
        this.cssClass = cssClass;
    }

    public static JpaCosmeticItemEntity fromDomain(be.kdg.platformbackend.cosmetic.domain.CosmeticItem cosmeticItem) {
        return new JpaCosmeticItemEntity(
                cosmeticItem.getItemId().id(),
                cosmeticItem.getName(),
                cosmeticItem.getDescription(),
                cosmeticItem.getPrice(),
                cosmeticItem.getCosmeticType(),
                cosmeticItem.getRarity(),
                cosmeticItem.getStyle().getPrimaryColor(),
                cosmeticItem.getStyle().getSecondaryColor(),
                cosmeticItem.getStyle().getImageUrl(),
                cosmeticItem.getStyle().getCssClass()
        );
    }

    public static CosmeticItem toDomain(JpaCosmeticItemEntity entity) {
        return new CosmeticItem(
                new be.kdg.platformbackend.cosmetic.domain.CosmeticItemId(entity.id),
                entity.name,
                entity.description,
                entity.price,
                entity.type,
                entity.rarity,
                new CosmeticStyle(
                        entity.primaryColor,
                        entity.secondaryColor,
                        entity.imageUrl,
                        entity.cssClass
                )
        );
    }
}
