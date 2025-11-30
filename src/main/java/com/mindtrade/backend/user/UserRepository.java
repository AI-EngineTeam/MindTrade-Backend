package com.mindtrade.backend.user;

import jakarta.servlet.http.HttpSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
    @Query(value = "SELECT id FROM User WHERE username = :username")
    Optional<Integer> findIdByUsername(String username);

    @Query(value = "SELECT role FROM User WHERE username = :username")
    Role findRoleByUsername(String username);
}
