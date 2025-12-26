package be.kdg.platformbackend.cosmetic.infrastructure.jpa.userCosmeticItem;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
public class JpaUserCosmeticItemId implements Serializable {
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "cosmetic_item_id", nullable = false)
    private UUID cosmeticItemId;

    protected JpaUserCosmeticItemId() {
    } // for JPA

    public JpaUserCosmeticItemId(UUID userId, UUID cosmeticItemId) {
        this.userId = userId;
        this.cosmeticItemId = cosmeticItemId;
    }
}
