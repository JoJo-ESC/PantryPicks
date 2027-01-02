package com.pantrypicks.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    /** Pass an email through {@link User#normalizeEmail} first. */
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
