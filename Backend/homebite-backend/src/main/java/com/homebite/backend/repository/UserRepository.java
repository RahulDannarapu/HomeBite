
package com.homebite.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.homebite.backend.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    // Check duplicate email excluding the current user
    boolean existsByEmailAndIdNot(String email, Long id);

    // Check duplicate phone excluding the current user
    boolean existsByPhoneAndIdNot(String phone, Long id);
}
