package be.kdg.platformbackend.user.domain;


import be.kdg.platformbackend.notification.domain.Notification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UserRepository {
    void create(User user);
    Optional<User> findById(UserId userId);
    void update(User user);

    Optional<User> findByUserEmail(String customerEmail);

    void save(User user);
    void deleteAll();

    List<User> findAll();

    List<User> findAllByLastSeenBefore(LocalDateTime threshold);

    List<Notification> findAllNotificationsByUserId(UserId id);

    List<User> findUsersById(List<UserId> members);
}
