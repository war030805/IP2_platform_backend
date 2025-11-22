package be.kdg.platformbackend.shared.domain;

public class UnauthorizedAccessToUserProfile extends RuntimeException {
    public UnauthorizedAccessToUserProfile(String message) {
        super(message);
    }
}
