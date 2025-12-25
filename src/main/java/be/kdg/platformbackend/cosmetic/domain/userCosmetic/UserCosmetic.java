package be.kdg.platformbackend.cosmetic.domain.userCosmetic;

import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticItemId;
import be.kdg.platformbackend.user.domain.UserId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;

@Entity
@Getter
public class UserCosmetic {
    private final UserId userId;
    private final CosmeticItemId cosmeticItemId;
    private boolean equipped;

    public UserCosmetic(UserId userId, CosmeticItemId cosmeticItemId, boolean equipped) {
        this.userId = userId;
        this.cosmeticItemId = cosmeticItemId;
        this.equipped = equipped;
    }

    public void equip() {
        this.equipped = true;
    }

    public void unequip() {
        this.equipped = false;
    }
}
