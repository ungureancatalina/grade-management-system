package ro.tpjad.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tpjad.auth.entity.User;

import java.util.Optional;

// Usernames are stored in lower case
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
