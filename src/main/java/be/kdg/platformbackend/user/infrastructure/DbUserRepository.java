package be.kdg.platformbackend.user.infrastructure;

import be.kdg.platformbackend.shared.domain.NotFoundException;
import be.kdg.platformbackend.user.domain.User;
import be.kdg.platformbackend.user.domain.UserRepository;
import be.kdg.platformbackend.user.infrastructure.jpa.JpaUserEntity;
import be.kdg.platformbackend.user.infrastructure.jpa.JpaUserRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DbUserRepository implements UserRepository {
    private final JpaUserRepository jpaUserRepository;

    public DbUserRepository(JpaUserRepository jpaUserRepository) {
        this.jpaUserRepository = jpaUserRepository;
    }


    @Override
    public void create(User user) {
        JpaUserEntity userEntity = JpaUserEntity.fromDomain(user);
        jpaUserRepository.save(userEntity);
    }

    @Override
    public Optional<User> findById(UUID userId) {
        return jpaUserRepository.findById(userId).map(JpaUserEntity::toDomain);
    }

    @Override
    public void update(User user) {
        JpaUserEntity userEntity = jpaUserRepository.findById(user.getId().id()).orElseThrow(() -> new NotFoundException("User not found"));
        userEntity.update(user);
        jpaUserRepository.save(userEntity);
    }

    @Override
    public void deleteAll() {
        jpaUserRepository.deleteAll();
    }

    @Override
    public List<User> findAll() {
        return jpaUserRepository.findAll().stream().map(JpaUserEntity::toDomain).toList();
    }

    @Override
    public List<User> findAllByLastSeenBefore(LocalDateTime threshold) {
        return jpaUserRepository.findAllByLastSeenBefore(threshold).stream().map(JpaUserEntity::toDomain).toList();
    }

    @Override
    public Optional<User> findByUserEmail(String customerEmail) {
        return jpaUserRepository.findByEmail(customerEmail).map(JpaUserEntity::toDomain);
    }

    @Override
    public void save(User user) {
        jpaUserRepository.save(JpaUserEntity.fromDomain(user));
    }
}
