package be.kdg.platformbackend.notification.domain;

import org.springframework.util.Assert;

import java.util.UUID;

public record NotificationId(UUID id) {
    public NotificationId{
        Assert.notNull(id, "notification Id must not be null");
    }
}
