package be.kdg.platformbackend.chat.api;

import be.kdg.platformbackend.chat.api.dto.CreateMessageDto;
import be.kdg.platformbackend.chat.api.dto.MessageDto;
import be.kdg.platformbackend.chat.application.ChatService;
import be.kdg.platformbackend.chat.domain.ChatId;
import be.kdg.platformbackend.chat.domain.ChatType;
import be.kdg.platformbackend.chat.domain.Message;
import be.kdg.platformbackend.chat.domain.MessageType;
import be.kdg.platformbackend.friends.domain.id.FriendshipId;
import be.kdg.platformbackend.lobby.domain.LobbyId;
import be.kdg.platformbackend.user.domain.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }


    @PostMapping
    public ResponseEntity<MessageDto> createMessage(
            @RequestBody CreateMessageDto createMessageDto,
            @AuthenticationPrincipal Jwt token
    ) {
        Message message= chatService.createMessage(
                createMessageDto.messageText(),
                UserId.fromToken(token),
                new ChatId(createMessageDto.chatId()),
                ChatType.valueOf(createMessageDto.chatType()),
                MessageType.PERSON
        );

        return ResponseEntity.ok(MessageDto.fromDomain(message));
    }

    @GetMapping("/{friendshipId}/friendship")
    private ResponseEntity<List<MessageDto>> getAllOfFriendship(
            @PathVariable UUID friendshipId,
            @AuthenticationPrincipal Jwt token
    ) {
        List<Message> messages= chatService.getAllOfFriendship(
                new FriendshipId(friendshipId),
                UserId.fromToken(token)
        );

        return ResponseEntity.ok(
                messages.stream()
                        .map(MessageDto::fromDomain)
                        .toList()
        );
    }


    @GetMapping("/{lobbyId}/lobby")
    private ResponseEntity<List<MessageDto>> getAllOfLobby(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt token
    ) {
        List<Message> messages= chatService.getAllOfLobby(
                new LobbyId(lobbyId),
                UserId.fromToken(token)
        );

        return ResponseEntity.ok(
                messages.stream()
                        .map(MessageDto::fromDomain)
                        .toList()
        );
    }
}
