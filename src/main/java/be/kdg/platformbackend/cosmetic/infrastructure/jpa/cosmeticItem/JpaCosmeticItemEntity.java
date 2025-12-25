package be.kdg.platformbackend.cosmetic.infrastructure.jpa.cosmeticItem;

import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticItem;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticRarity;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticStyle;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticItemId;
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

    protected JpaCosmeticItemEntity() {
    } // for JPA

    public JpaCosmeticItemEntity(UUID id, String name, String description, int price, CosmeticType type, CosmeticRarity rarity, String primaryColor, String secondaryColor, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.type = type;
        this.rarity = rarity;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.imageUrl = imageUrl;
    }

    public static JpaCosmeticItemEntity fromDomain(CosmeticItem cosmeticItem) {
        return new JpaCosmeticItemEntity(
                cosmeticItem.getItemId().id(),
                cosmeticItem.getName(),
                cosmeticItem.getDescription(),
                cosmeticItem.getPrice(),
                cosmeticItem.getCosmeticType(),
                cosmeticItem.getRarity(),
                cosmeticItem.getStyle().getPrimaryColor(),
                cosmeticItem.getStyle().getSecondaryColor(),
                cosmeticItem.getStyle().getImageUrl()
        );
    }

    public static CosmeticItem toDomain(JpaCosmeticItemEntity entity) {
        return new CosmeticItem(
                new CosmeticItemId(entity.id),
                entity.name,
                entity.description,
                entity.price,
                entity.type,
                entity.rarity,
                new CosmeticStyle(
                        entity.primaryColor,
                        entity.secondaryColor,
                        entity.imageUrl
                )
        );
    }
}
