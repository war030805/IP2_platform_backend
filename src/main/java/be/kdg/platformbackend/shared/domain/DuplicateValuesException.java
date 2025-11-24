package be.kdg.keepdishesgoing.platformbackend.shared.domain;

public class DuplicateValuesException extends RuntimeException {
    public DuplicateValuesException(String message) {
        super(message);
    }
}
