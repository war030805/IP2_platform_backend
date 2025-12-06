package be.kdg.platformbackend.library.api.dto;

import java.util.List;
import java.util.UUID;

public record GameStart(UUID gameId, UUID host, List<UUID> members, String urlFrontEnd) {
}
