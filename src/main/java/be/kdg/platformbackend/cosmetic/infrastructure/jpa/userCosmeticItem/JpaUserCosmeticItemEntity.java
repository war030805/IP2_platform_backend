package be.kdg.platformbackend.cosmetic.infrastructure.jpa.userCosmeticItem;

import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticItemId;
import be.kdg.platformbackend.cosmetic.domain.userCosmetic.UserCosmetic;
import be.kdg.platformbackend.user.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_cosmetic_items")
public class JpaUserCosmeticItemEntity {
        @EmbeddedId
        private JpaUserCosmeticItemId id;

        @Column(nullable = false)
        private boolean equipped;

        protected JpaUserCosmeticItemEntity() {
        } // for JPA

        public JpaUserCosmeticItemEntity(JpaUserCosmeticItemId id, boolean equipped) {
            this.id = id;
            this.equipped = equipped;
        }

        public static JpaUserCosmeticItemEntity fromDomain(UserCosmetic userCosmetic) {
            return new JpaUserCosmeticItemEntity(
                    new JpaUserCosmeticItemId(
                            userCosmetic.getUserId().id(),
                            userCosmetic.getCosmeticItemId().id()
                    ),
                    userCosmetic.isEquipped()
            );
        }

        public static UserCosmetic toDomain(JpaUserCosmeticItemEntity entity) {
            return new UserCosmetic(
                    new UserId(entity.id.getUserId()),
                    new CosmeticItemId(entity.id.getCosmeticItemId()),
                    entity.equipped
            );
        }
}
