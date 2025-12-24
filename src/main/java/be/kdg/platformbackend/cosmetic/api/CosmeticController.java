package be.kdg.platformbackend.cosmetic.api;

import be.kdg.platformbackend.cosmetic.api.dto.CosmeticItemDto;
import be.kdg.platformbackend.cosmetic.application.CosmeticService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
}
