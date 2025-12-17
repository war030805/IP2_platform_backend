package be.kdg.platformbackend.chat.api.dto;

import be.kdg.platformbackend.chat.domain.ChatType;

import java.util.UUID;

public record CreateMessageDto(
        UUID chatId,
        String messageText,
        ChatType chatType
) {
}
