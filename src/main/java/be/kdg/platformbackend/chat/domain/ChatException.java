package be.kdg.platformbackend.chat.domain;

public class ChatException extends RuntimeException {
    public ChatException(String message) {
        super(message);
    }
}
