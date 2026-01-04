package be.kdg.platformbackend.shared.application;

import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;

import java.util.List;
import java.util.Optional;

public interface FacadeFindByIdOptionalUserService {
    Optional<User> findByIdOptional(UserId host);

    void saveUserWithNotifications(User user);

    List<User> findUsersByIds(List<UserId> members);
}
