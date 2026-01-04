package be.kdg.platformbackend.user.application;

import be.kdg.platformbackend.shared.application.FacadeFindByIdOptionalUserService;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserId;
import be.kdg.platformbackend.user.domain.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FindByIdOptionalUserService implements FacadeFindByIdOptionalUserService {
    private final UserRepository userRepository;

    public FindByIdOptionalUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> findByIdOptional(UserId userId) {
        return this.userRepository.findById(userId);
    }

    @Override
    public void saveUserWithNotifications(User user){
        userRepository.save(user);
    }

    @Override
    public List<User> findUsersByIds(List<UserId> members) {
        return userRepository.findUsersById(members);
    }

}
