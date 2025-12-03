package be.kdg.platformbackend.user.domain;


import java.util.List;
import java.util.Optional;

public interface UserRepository {
    void create(User user);
    Optional<User> findById(UserId userId);
    void update(User user);

    Optional<User> findByUserEmail(String customerEmail);

    void save(User user);
    void deleteAll();

    List<User> findAll();
}
