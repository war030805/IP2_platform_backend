package be.kdg.keepdishesgoing.platformbackend.shared.domain;

public class UnauthorizedAccessToUserProfile extends RuntimeException {
    public UnauthorizedAccessToUserProfile(String message) {
        super(message);
    }
}
