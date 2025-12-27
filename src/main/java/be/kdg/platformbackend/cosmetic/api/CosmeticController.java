package be.kdg.platformbackend.cosmetic.api;

import be.kdg.platformbackend.cosmetic.api.dto.CosmeticItemDto;
import be.kdg.platformbackend.cosmetic.api.dto.EquippedCosmeticItemDto;
import be.kdg.platformbackend.cosmetic.application.CosmeticService;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cosmetics")
public class CosmeticController {
    private final CosmeticService cosmeticService;

    public CosmeticController(CosmeticService cosmeticService) {
        this.cosmeticService = cosmeticService;
    }

    @GetMapping
    public ResponseEntity<List<CosmeticItemDto>> getAllCosmetics() {
        var cosmetics = cosmeticService.getAllCosmetics();
        return ResponseEntity.ok(cosmetics.stream().map(CosmeticItemDto::from).toList());
    }

    @PostMapping("/{cosmeticId}/purchase")
    public ResponseEntity<Void> purchaseCosmetic(
            @PathVariable UUID cosmeticId,
            @AuthenticationPrincipal Jwt token
    ) {
        var userId = UserId.createFromToken(token);

        cosmeticService.purchaseCosmeticItem(userId, cosmeticId);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/user")
    public ResponseEntity<List<CosmeticItemDto>> getAllCosmeticsForUser(@AuthenticationPrincipal Jwt token) {
        var userId = UserId.createFromToken(token);
        var cosmetics = cosmeticService.getAllCosmeticsByUserId(userId);
        return ResponseEntity.ok(cosmetics.stream().map(CosmeticItemDto::from).toList());
    }

    @PatchMapping("{cosmeticId}/equip")
    public ResponseEntity<Void> equipCosmeticItem(
            @AuthenticationPrincipal Jwt token,
            @PathVariable UUID cosmeticId
    ) {
        var userId = UserId.createFromToken(token);

        cosmeticService.equipCosmeticItem(userId, cosmeticId);

        return ResponseEntity.ok().build();
    }

    @PatchMapping("{cosmeticId}/unequip")
    public ResponseEntity<Void> unequipCosmeticItem(
            @AuthenticationPrincipal Jwt token,
            @PathVariable UUID cosmeticId
    ) {
        var userId = UserId.createFromToken(token);

        cosmeticService.unequipCosmeticItem(userId, cosmeticId);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/users/{userId}/equipped")
    public ResponseEntity<List<EquippedCosmeticItemDto>> getEquippedCosmetics(@PathVariable UUID userId) {
        List<EquippedCosmeticItemDto> equipped = cosmeticService.getEquippedItemsByUserId(userId);
        return ResponseEntity.ok(equipped);
    }
}
