package be.kdg.keepdishesgoing.platformbackend.user.domain;


import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    void create(User user);
    Optional<User> findById(UUID userId);
    void update(User user);
}
