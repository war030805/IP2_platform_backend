package be.kdg.keepdishesgoing.platformbackend.shared.domain;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
