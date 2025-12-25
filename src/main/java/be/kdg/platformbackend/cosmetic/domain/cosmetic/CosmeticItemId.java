package be.kdg.platformbackend.cosmetic.domain.cosmetic;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import org.springframework.util.Assert;

import java.util.UUID;

public record CosmeticItemId(UUID id) {
    public CosmeticItemId {
        Assert.notNull(id, "CustomizationId must not be null");
    }

    public static CosmeticItemId random() {
        return new CosmeticItemId(UUID.randomUUID());
    }

    public static CosmeticItemId createFromString(String s) {
        return new CosmeticItemId(UUID.fromString(s));
    }

    public NotFoundException notFound() {
        return new NotFoundException("Customazation with id [ "+ id +" ]  not found");
    }
}
