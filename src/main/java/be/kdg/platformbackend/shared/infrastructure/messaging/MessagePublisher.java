package be.kdg.platformbackend.shared.infrastructure.messaging;

public interface MessagePublisher {
    void publish(String exchange, String routingKey, Object message);
}
