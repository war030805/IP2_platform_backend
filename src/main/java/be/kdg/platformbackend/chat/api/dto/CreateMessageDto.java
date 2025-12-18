package be.kdg.platformbackend.chat.api.dto;

import java.util.UUID;

public record CreateMessageDto(
        UUID chatId,
        String messageText,
        String chatType
) {
}
