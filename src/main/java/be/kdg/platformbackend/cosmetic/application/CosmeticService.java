package be.kdg.platformbackend.cosmetic.application;

import be.kdg.platformbackend.cosmetic.domain.CosmeticItem;
import be.kdg.platformbackend.cosmetic.domain.CosmeticRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional
@Service
public class CosmeticService {
    private final CosmeticRepository cosmeticRepository;

    public CosmeticService(CosmeticRepository cosmeticRepository) {
        this.cosmeticRepository = cosmeticRepository;
    }

    public List<CosmeticItem> getAllCosmetics() {
        return cosmeticRepository.findAllCosmetics();
    }
}
