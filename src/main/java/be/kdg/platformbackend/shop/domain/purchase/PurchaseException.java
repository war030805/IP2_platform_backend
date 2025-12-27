package be.kdg.platformbackend.shop.domain.purchase;

public class PurchaseException extends RuntimeException {
    public PurchaseException(String message) {
        super(message);
    }
}
