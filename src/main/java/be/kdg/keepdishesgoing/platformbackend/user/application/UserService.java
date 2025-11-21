package be.kdg.keepdishesgoing.platformbackend.user.application;

import be.kdg.keepdishesgoing.platformbackend.shared.domain.NotFoundException;
import be.kdg.keepdishesgoing.platformbackend.user.domain.User;
import be.kdg.keepdishesgoing.platformbackend.user.domain.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UserService {
    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public void create(User user){
        this.users.create(user);
    }

    public User findById(UUID userId){
        return this.users.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
    }

    public void update(User user){
        this.users.update(user);
    }
}
