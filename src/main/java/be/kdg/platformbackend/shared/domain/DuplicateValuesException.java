package be.kdg.platformbackend.shared.domain;

public class DuplicateValuesException extends RuntimeException {
    public DuplicateValuesException(String message) {
        super(message);
    }
}
