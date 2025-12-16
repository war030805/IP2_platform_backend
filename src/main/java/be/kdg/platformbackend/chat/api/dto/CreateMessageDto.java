package be.kdg.platformbackend.chat.api.dto;

import java.util.UUID;

public record CreateMessageDto(
        UUID friendshipId,
        String messageText
) {
}
