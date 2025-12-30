package be.kdg.platformbackend.cosmetic.application;

import be.kdg.platformbackend.cosmetic.api.dto.EquippedCosmeticItemDto;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticItem;
import be.kdg.platformbackend.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.platformbackend.cosmetic.domain.userCosmetic.UserCosmetic;
import be.kdg.platformbackend.cosmetic.domain.userCosmetic.UserCosmeticRepository;
import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.shared.application.FacadeUserService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class CosmeticService {
    private final CosmeticRepository cosmeticRepository;
    private final FacadeFindByIdOptionalUserService findByIdOptionalUserService;
    private final FacadeUserService facadeUserService;
    private final UserCosmeticRepository userCosmeticRepository;

    public CosmeticService(CosmeticRepository cosmeticRepository, FacadeFindByIdOptionalUserService findByIdOptionalUserService, FacadeUserService facadeUserService, UserCosmeticRepository userCosmeticRepository) {
        this.cosmeticRepository = cosmeticRepository;
        this.findByIdOptionalUserService = findByIdOptionalUserService;
        this.facadeUserService = facadeUserService;
        this.userCosmeticRepository = userCosmeticRepository;
    }

    public List<CosmeticItem> getAllCosmetics() {
        return cosmeticRepository.findAllCosmetics();
    }

    public void purchaseCosmeticItem(UserId userId, UUID cosmeticId) {
        findByIdOptionalUserService.findByIdOptional(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        var cosmeticItem = cosmeticRepository.findById(cosmeticId)
                .orElseThrow(() -> new IllegalArgumentException("Cosmetic item not found"));

        boolean alreadyOwned = userCosmeticRepository.existsByIdUserIdAndIdCosmeticItemId(cosmeticId, userId);

        if (alreadyOwned) {
            throw new IllegalStateException("User already owns this cosmetic item");
        }

        facadeUserService.subtractPoints(userId, cosmeticItem.getPrice());

        userCosmeticRepository.save(new UserCosmetic(userId, cosmeticItem.getItemId(),false));
    }

    public void equipCosmeticItem(UserId userId, UUID cosmeticId) {
        findByIdOptionalUserService.findByIdOptional(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        var userCosmetic = userCosmeticRepository.findByIdUserIdAndIdCosmeticItemId(userId, cosmeticId);
        var cosmeticItem = cosmeticRepository.findById(cosmeticId)
                .orElseThrow(() -> new IllegalArgumentException("Cosmetic item not found"));
        var sameTypeCosmetics = userCosmeticRepository.findByUserIdAndType(userId, cosmeticItem.getCosmeticType());
        for (var c : sameTypeCosmetics) {
            c.unequip();
            userCosmeticRepository.save(c);
        }

        userCosmetic.equip();
        userCosmeticRepository.save(userCosmetic);
    }

    public void unequipCosmeticItem(UserId userId, UUID cosmeticId) {
        findByIdOptionalUserService.findByIdOptional(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        var userCosmetic = userCosmeticRepository.findByIdUserIdAndIdCosmeticItemId(userId, cosmeticId);
        userCosmetic.unequip();
        userCosmeticRepository.save(userCosmetic);
    }

    public List<CosmeticItem> getAllCosmeticsByUserId(UserId userId) {
        findByIdOptionalUserService.findByIdOptional(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        var userCosmetics = userCosmeticRepository.findByUserId(userId);
        return userCosmetics.stream()
                .map(uc -> cosmeticRepository.findById(uc.getCosmeticItemId().id())
                        .orElseThrow(() -> new IllegalArgumentException("Cosmetic item not found")))
                .collect(Collectors.toList());
    }

    public List<EquippedCosmeticItemDto> getEquippedItemsByUserId(UUID userId) {
        var userIdObj = new UserId(userId);
        findByIdOptionalUserService.findByIdOptional(userIdObj).orElseThrow(() -> new IllegalArgumentException("User not found"));
        var equippedItems = userCosmeticRepository.findEquippedByUserId(userIdObj);

        if (equippedItems == null || equippedItems.isEmpty()) {
            return List.of();
        }

        return equippedItems.stream().map(uc -> {
            var item = cosmeticRepository.findById(uc.getCosmeticItemId().id())
                    .orElseThrow(() -> new IllegalArgumentException("Cosmetic item not found"));
            return new EquippedCosmeticItemDto(
                    item.getItemId().id(),
                    item.getName(),
                    item.getCosmeticType(),
                    true,
                    item.getStyle().getImageUrl(),
                    item.getStyle().getPrimaryColor(),
                    item.getStyle().getSecondaryColor()
            );
        }).collect(Collectors.toList());
    }
}
